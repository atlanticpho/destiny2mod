param(
 [Parameter(Mandatory=$true)][string]$Plan,
 [Parameter(Mandatory=$true)][string]$CharmDirectory,
 [Parameter(Mandatory=$true)][string]$OutDirectory
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$taskPlan=Get-Content -LiteralPath $Plan -Raw | ConvertFrom-Json
if($taskPlan.source_hash -ne '80A8AD97' -or $taskPlan.blocks.Count -ne 1){throw 'Only the single admitted current candidate block is allowed'}
if(Test-Path -LiteralPath $OutDirectory){throw 'Use a NEW block output directory'}
$taskTiger=Join-Path $CharmDirectory 'Tiger.dll'
$taskOodle=Join-Path $CharmDirectory 'ThirdParty/oo2core_9_win64.dll'
foreach($taskDependency in @(@($taskTiger,$taskPlan.tiger.sha256),@($taskOodle,$taskPlan.oodle.sha256))){
 if((Get-FileHash -LiteralPath $taskDependency[0] -Algorithm SHA256).Hash.ToLowerInvariant() -ne $taskDependency[1]){throw 'Pinned current extraction dependency changed'}
}
Add-Type -TypeDefinition @'
using System; using System.Reflection; using System.Runtime.Loader; using System.IO;
using System.Security.Cryptography; using System.Collections.Generic;
public sealed class CandidateBlockLoader:AssemblyLoadContext {
 readonly string root, nativeHash;
 public readonly List<string> ManagedLoads=new List<string>();
 public readonly List<string> NativeLoads=new List<string>();
 public CandidateBlockLoader(string r,string h):base("CandidateCurrentBlock",false){root=r;nativeHash=h;}
 protected override Assembly Load(AssemblyName n){
  var p=Path.Combine(root,n.Name+".dll");
  if(!File.Exists(p))return null;
  ManagedLoads.Add(Path.GetFullPath(p));return LoadFromAssemblyPath(p);
 }
 protected override IntPtr LoadUnmanagedDll(string n){
  var p=Path.GetFullPath(Path.Combine(root,n));
  var allowed=Path.GetFullPath(Path.Combine(root,"ThirdParty","oo2core_9_win64.dll"));
  if(!String.Equals(p,allowed,StringComparison.OrdinalIgnoreCase))throw new DllNotFoundException("Rejected undeclared native library: "+n);
  using(var s=File.OpenRead(p)){
   var actual=Convert.ToHexString(SHA256.HashData(s)).ToLowerInvariant();
   if(actual!=nativeHash)throw new DllNotFoundException("Pinned Oodle SHA differs");
  }
  NativeLoads.Add(p);return LoadUnmanagedDllFromPath(p);
 }
}
'@
$taskContext=[CandidateBlockLoader]::new([IO.Path]::GetFullPath($CharmDirectory),$taskPlan.oodle.sha256)
$taskAssembly=$taskContext.LoadFromAssemblyPath([IO.Path]::GetFullPath($taskTiger))
$taskType=$taskAssembly.GetType('Tiger.DESTINY2_BEYONDLIGHT_3402.Package',$true)
$taskPackage=$taskType.GetConstructor(@([string])).Invoke(@([string]$taskPlan.metadata_package.path))
$taskBase=$taskType.BaseType
$taskPrivate=[Reflection.BindingFlags]'NonPublic,Instance'
$taskEntries=$taskBase.GetField('FileEntries',$taskPrivate).GetValue($taskPackage)
$taskFile=$taskEntries[[int]$taskPlan.entry.index]
$taskCount=$taskBase.GetMethod('GetBlockCount',$taskPrivate).Invoke($taskPackage,@($taskFile))
if($taskFile.StartingBlockIndex -ne $taskPlan.entry.starting_block_index -or $taskFile.StartingBlockOffset -ne $taskPlan.entry.starting_block_offset -or $taskFile.FileSize -ne $taskPlan.entry.bytes -or $taskCount -ne 1){throw 'Current Tiger file placement differs from original package-table parse'}
$taskBlocks=$taskBase.GetField('BlockEntries',$taskPrivate).GetValue($taskPackage)
$taskExpected=$taskPlan.blocks[0]
$taskBlock=$taskBlocks[[int]$taskExpected.block_index]
if($taskBlock.Offset -ne $taskExpected.physical_offset -or $taskBlock.Size -ne $taskExpected.physical_bytes -or $taskBlock.PatchId -ne $taskExpected.physical_patch -or $taskBlock.BitFlag -ne $taskExpected.flags){throw 'Current Tiger block interpretation differs from original metadata bytes'}
$taskPatch=$taskBase.GetMethod('GetSpecificPackagePatchPath',$taskPrivate).Invoke($taskPackage,@([ushort]$taskBlock.PatchId))
if([IO.Path]::GetFullPath($taskPatch) -ne [IO.Path]::GetFullPath($taskExpected.physical_package.path)){throw 'Current Tiger patch path differs from independently parsed physical provenance'}
$taskCipher=[IO.File]::ReadAllBytes([string]$taskExpected.saved_cipher.path)
if($taskCipher.Length -ne $taskBlock.Size -or [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($taskCipher)).ToLowerInvariant() -ne $taskExpected.saved_cipher.sha256){throw 'Actual bounded original cipher block differs'}
$taskDecrypt=$taskBase.GetMethod('DecryptAndDecompressBlockBufferIfRequired',$taskPrivate)
if(!$taskDecrypt){throw 'Current Tiger bounded decrypt/decompress method absent'}
# Invoke the same exact actual block transform called by public GetFileBytes.
# No strategy, entity, animation decoder, actor, UI or game is initialized.
$taskDecoded=[byte[]]$taskDecrypt.Invoke($taskPackage,@([byte[]]$taskCipher,$taskBlock))
if($taskDecoded.Length -ne 262144){throw 'Actual decompressed block extent differs'}
$taskSlice=[byte[]]::new([int]$taskFile.FileSize)
[Array]::Copy($taskDecoded,[int]$taskFile.StartingBlockOffset,$taskSlice,0,$taskSlice.Length)
$taskSliceSha=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($taskSlice)).ToLowerInvariant()
if($taskSliceSha -ne $taskPlan.expected_raw_sha256){throw 'Physical block slice differs from admitted extracted source'}
$null=New-Item -ItemType Directory -Path $OutDirectory
$taskBlockPath=Join-Path $OutDirectory 'block179-decrypted-decompressed.bin'
$taskSlicePath=Join-Path $OutDirectory '80A8AD97-from-physical-block.bin'
[IO.File]::WriteAllBytes($taskBlockPath,$taskDecoded)
[IO.File]::WriteAllBytes($taskSlicePath,$taskSlice)
$taskManaged=@($taskContext.Assemblies|ForEach-Object{
 if($_.Location){[ordered]@{path=$_.Location;sha256=(Get-FileHash -LiteralPath $_.Location -Algorithm SHA256).Hash.ToLowerInvariant();assembly_name=$_.FullName}}
})
$taskReceipt=[ordered]@{
 source_hash='80A8AD97';assembly_name=$taskAssembly.FullName;assembly_mvid=$taskAssembly.ManifestModule.ModuleVersionId.ToString()
 package_class=$taskType.FullName;package_path=[string]$taskPlan.metadata_package.path
 actual_file_starting_block_index=$taskFile.StartingBlockIndex;actual_file_starting_block_offset=$taskFile.StartingBlockOffset;actual_file_bytes=$taskFile.FileSize
 actual_block_count=$taskCount;actual_block_index=[int]$taskExpected.block_index;actual_physical_patch=$taskBlock.PatchId;actual_physical_package_path=[string]$taskPatch
 actual_physical_offset=$taskBlock.Offset;actual_cipher_bytes=$taskBlock.Size;actual_flags=$taskBlock.BitFlag
 transform_method=$taskDecrypt.ToString();decompressed_block_path=[IO.Path]::GetFullPath($taskBlockPath);decompressed_block_bytes=$taskDecoded.Length
 decompressed_block_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($taskDecoded)).ToLowerInvariant()
 actual_slice_path=[IO.Path]::GetFullPath($taskSlicePath);actual_slice_bytes=$taskSlice.Length;actual_slice_sha256=$taskSliceSha
 managed_assemblies=$taskManaged;native_library_loads=@($taskContext.NativeLoads.ToArray())
 game_started=$false;old_animation_decoder_executed=$false;strategy_initialized=$false;workbench_started=$false
 exact_current_block_transform_executed=$true;skill_binding_verified=$false;rig_binding_verified=$false;ready_to_port=$false
}
$taskReceipt|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutDirectory 'block_extraction_receipt.json') -Encoding utf8
Write-Output "Current block179 physical patch$($taskBlock.PatchId) transformed; slice $($taskSlice.Length) SHA256=$taskSliceSha"
