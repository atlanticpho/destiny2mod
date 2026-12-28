param(
    [string[]]$Entities=@('80C31379'),
    [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
    [string]$Strategy='DESTINY2_LATEST',
    [string]$CharmDirectory='D:/download/Charm_Latest',
    [string]$OutputDirectory='E:/A1/loot/source',
    [switch]$Mesh,
    [string]$ShellName='',
    [string]$Detail='MostDetailed'
)
$ErrorActionPreference='Stop'
Add-Type -TypeDefinition @'
using System; using System.IO; using System.Reflection; using System.Runtime.Loader;
public class GhostAssetLoader:AssemblyLoadContext {
 private readonly string root;
 public GhostAssetLoader(string path):base("GhostAssets",false){root=path;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
$ctx=[GhostAssetLoader]::new($CharmDirectory)
$a=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
$strategyValue=[Enum]::Parse($a.GetType('Tiger.TigerStrategy'),$Strategy)
$null=$a.GetType('Tiger.Strategy').GetMethod('AddNewStrategy').Invoke($null,@($strategyValue,[string](Join-Path $GameDirectory 'packages'),$true))
foreach($name in @('Tiger.SchemaDeserializer','Tiger.PackageResourcer','Tiger.FileResourcer','Tiger.Schema.Hash64Map','Tiger.GlobalStrings','Tiger.Schema.Globals')){
    $t=$a.GetType($name);$setup=$t.BaseType.GetMethod('Setup');if(!$setup){$setup=$t.BaseType.GetMethod('LazyInit')};$null=$setup.Invoke($null,@())
}
$null=New-Item -ItemType Directory -Force -Path $OutputDirectory
if($ShellName){
    $t=$a.GetType('Tiger.Schema.Investment.Investment');$setup=$t.BaseType.GetMethod('Setup');if(!$setup){$setup=$t.BaseType.GetMethod('LazyInit')};$null=$setup.Invoke($null,@())
    $get=$t.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
    $inv=$get.Invoke($null,@());$items=@($inv.GetInventoryItems().GetAwaiter().GetResult()|Where-Object {$inv.GetItemName($_) -eq $ShellName})
    $shells=@();$Entities=@()
    foreach($item in $items){
        $method=$inv.GetType().GetMethods()|Where-Object {$_.Name -eq 'GetEntitiesFromHash'}|Select-Object -First 1
        $entitiesFound=if($method.GetParameters()[0].ParameterType.Name -eq 'InventoryItem'){$inv.GetEntitiesFromHash($item)}else{$inv.GetEntitiesFromHash($item.TagData.InventoryItemHash)}
        $tags=@($entitiesFound|ForEach-Object {$_.Hash.ToString()});$Entities+=$tags
        $shells+=@{name=$inv.GetItemName($item);inventory_hash=$item.TagData.InventoryItemHash.Hash32;entities=$tags}
    }
    ConvertTo-Json -InputObject @($shells) -Depth 5|Set-Content (Join-Path $OutputDirectory 'shells.json') -Encoding utf8
    if(!$Entities.Count){throw "No shell entities for $ShellName"}
}
$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $raw
function Vec3($v){return ,@($v.X,$v.Y,$v.Z)}
function Vec4($v){return ,@($v.X,$v.Y,$v.Z,$v.W)}
function Save-Tag($obj){
    if(!$obj -or !$obj.Hash){return}
    $dest=Join-Path $raw ($obj.Hash.ToString()+'.bin');[IO.File]::WriteAllBytes($dest,$obj.GetData())
}
function Describe($obj){
    $fields=@{};if(!$obj){return $fields}
    foreach($f in $obj.GetType().GetFields()){
        $v=$f.GetValue($obj)
        if($null -eq $v){$fields[$f.Name]=$null}
        elseif($v.Hash){$fields[$f.Name]=@{type=$v.GetType().FullName;hash=[string]$v.Hash}}
        elseif($v -is [ValueType] -or $v -is [string]){$fields[$f.Name]=[string]$v}
        else{$fields[$f.Name]=@{type=$v.GetType().FullName;count=$v.Count;value=[string]$v}}
    };return $fields
}
if($Mesh){
    $dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
    $null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
}
$records=@()
foreach($tag in $Entities){
    try {
        $fh=$a.GetType('Tiger.FileHash').GetConstructor(@([string])).Invoke(@($tag))
        $obj=$a.GetType('Tiger.Schema.Entity.Entity').GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($fh,$true))
        Save-Tag $obj;Save-Tag $obj.Skeleton;Save-Tag $obj.ControlRig
        $bones=@();if($obj.Skeleton){$bones=@($obj.Skeleton.GetBoneNodes()|ForEach-Object {@{index=$_.Index;parent=$_.ParentNodeIndex;hash=[string]$_.Hash;name=$_.HashString;rotation=(Vec4 $_.DefaultObjectSpaceTransform.QuaternionRotation);position=(Vec3 $_.DefaultObjectSpaceTransform.Translation);scale=$_.DefaultObjectSpaceTransform.Scale}})}
        $row=@{entity=$tag;strategy=$Strategy;model=[string]$obj.Model.Hash;skeleton=[string]$obj.Skeleton.Hash;control=[string]$obj.ControlRig.Hash;bones=$bones;fields=(Describe $obj);tag_fields=(Describe $obj.TagData)}
        $row.properties=@($obj.GetType().GetProperties()|ForEach-Object {$_.ToString()})
        $row.component_methods=@($obj.TagData.EntityComponents.GetType().GetMethods()|Where-Object {$_.Name -match 'Enumerate|Read'}|ForEach-Object {$_.ToString()})
        $row.reader_methods=@($obj.GetType().GetMethods()|Where-Object {$_.Name -match 'Reader|Resource|Component'}|ForEach-Object {$_.ToString()})
        $components=@()
        foreach($hash in $obj.Components){
            $ctor=$a.GetType('Tiger.Schema.Entity.EntityComponent').GetConstructors()|Sort-Object {$_.GetParameters().Count}|Select-Object -First 1
            $component=if($ctor.GetParameters().Count -eq 2){$ctor.Invoke(@($hash,$true))}else{$ctor.Invoke(@($hash))}
            Save-Tag $component;$head=$component.GetUnk10($false);$body=$component.GetUnk18()
            $components+=@{hash=[string]$hash;head=$(if($head){$head.GetType().FullName}else{'unknown'});body=$(if($body){$body.GetType().FullName}else{'unknown'});head_fields=(Describe $head);fields=(Describe $body)}
        }
        $row.components=$components
        if($Mesh -and $obj.Model){
            $dest=Join-Path $OutputDirectory $tag;$textures=Join-Path $dest 'textures';$null=New-Item -ItemType Directory -Force -Path $textures
            $obj.SaveTexturePlates($dest)
            $parts=@();foreach($part in $obj.Load([Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),$Detail))){
                $txs=@();foreach($tx in $part.Material.Pixel.EnumerateTextures()){
                    if(!$tx.Texture){continue};$path=Join-Path $textures $tx.Texture.Hash.ToString();if(!(Test-Path ($path+'.png'))){$tx.Texture.SavetoFile($path,0)}
                    $txs+=@{slot=$tx.TextureIndex;hash=[string]$tx.Texture.Hash}
                }
                Save-Tag $part.Material
                $parts+=@{index=$part.Index;group=$part.GroupIndex;mesh_index=$part.MeshIndex;variant_shader=$part.VariantShaderIndex;dye_index=$part.GearDyeChangeColorIndex;colours=@($part.VertexColours|ForEach-Object {Vec4 $_});colour_slots=@($part.VertexColourSlots|ForEach-Object {Vec4 $_});uv1=@($part.VertexTexcoords1|ForEach-Object {,@($_.X,$_.Y)});material=[string]$part.Material.Hash;render_stage=[string]$part.RenderStage;lod=[string]$part.LodCategory;textures=$txs;positions=@($part.VertexPositions|ForEach-Object {Vec3 $_});normals=@($part.VertexNormals|ForEach-Object {Vec3 $_});tangents=@($part.VertexTangents|ForEach-Object {Vec4 $_});uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});triangles=@($part.Indices|ForEach-Object {Vec3 $_});vertex_indices=@($part.VertexIndices);weights=@($part.VertexWeights|ForEach-Object {@{indices=(Vec4 $_.WeightIndices);values=(Vec4 $_.WeightValues)}})}
            }
            ConvertTo-Json -InputObject @($parts) -Depth 12 -Compress|Set-Content (Join-Path $dest 'mesh.json') -Encoding utf8
            ConvertTo-Json -InputObject @($bones) -Depth 7|Set-Content (Join-Path $dest 'skeleton.json') -Encoding utf8
            $row.parts=$parts.Count
        }
        $records+=$row;Write-Output "ENTITY $tag model=$($row.model) skeleton=$($row.skeleton) control=$($row.control) bones=$($bones.Count)"
    }catch{$records+=@{entity=$tag;error=$_.Exception.ToString()};Write-Output "FAILED $tag $($_.Exception.Message)"}
}
ConvertTo-Json -InputObject @($records) -Depth 12|Set-Content (Join-Path $OutputDirectory 'entities.json') -Encoding utf8
if($ShellName -and $Mesh){
    $section=$item.TagData.Unk90.GetValue($item.GetReader());$dyes=@{}
    foreach($entry in @($section.DefaultDyes)+@($section.LockedDyes)){
        $dye=$inv.GetDyeFromIndex($entry.GetDyeIndex());if(!$dye){continue}
        $channel=$inv.GetChannelHashFromIndex($entry.GetChannelIndex())
        $label=$a.GetType('Tiger.Schema.Dye').GetMethod('GetChannelName').Invoke($null,@($channel));$dyes[$label]=$dye
    }
    $template=Get-Content -Raw (Join-Path $CharmDirectory 'Exporters/blender_api_template.py');$ordinal=0;$dyeRows=@()
    $textures=Join-Path $OutputDirectory 'textures';$null=New-Item -ItemType Directory -Force -Path $textures
    foreach($label in @('GhostMain','GhostHighlights','GhostDecals')){
        $ordinal++;$dye=$dyes[$label];$info=$dye.GetDyeInfo();$fields=@{}
        foreach($field in $info.GetType().GetFields()){
            $v=$field.GetValue($info);$fields[$field.Name]=@($v.X,$v.Y,$v.Z,$v.W)
            $attribute=@($field.CustomAttributes)[0];if(!$attribute){continue};$placeholder=[string]$attribute.ConstructorArguments[0].Value
            foreach($axis in @('X','Y','Z','W')){$template=$template.Replace("$placeholder$ordinal.$axis",$v.$axis.ToString('R',[Globalization.CultureInfo]::InvariantCulture))}
        }
        $tx=@($dye.TagData.Pixel.Value.EnumerateTextures())
        foreach($t in $tx){$t.Texture.SavetoFile((Join-Path $textures $t.Texture.Hash),0)}
        $template=$template.Replace("DiffMap$ordinal",$tx[0].Texture.Hash.ToString()+'.png').Replace("NormMap$ordinal",$tx[1].Texture.Hash.ToString()+'.png')
        $dyeRows+=@{channel=$label;hash=[string]$dye.Hash;fields=$fields;textures=@($tx|ForEach-Object {[string]$_.Texture.Hash})}
    }
    if($ordinal -ne 3){throw "Expected three Generalist dye channels; found $($dyes.Keys -join ',')"}
    $template=$template.Replace('OUTPUTPATH','Textures').Replace('SHADERNAMEENUM','mountaintop_native')
    Set-Content -LiteralPath (Join-Path $OutputDirectory 'native_shader.py') -Value $template -Encoding utf8
    ConvertTo-Json -InputObject $dyeRows -Depth 8|Set-Content (Join-Path $OutputDirectory 'dyes.json') -Encoding utf8
    Write-Output "DYES $($dyes.Keys -join ',')"
}
