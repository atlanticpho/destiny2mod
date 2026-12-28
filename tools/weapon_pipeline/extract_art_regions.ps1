# Retain source region order. Charm's GetEntitiesFromHash flattens every alternative.
function Read-WeaponArtRegions($inventory, $weapon) {
    $flags=[Reflection.BindingFlags]'Instance,NonPublic'
    $table=$inventory.GetType().GetField('_entityAssignmentTag',$flags).GetValue($inventory)
    $resolve=$inventory.GetType().GetMethod('GetEntityFromAssignmentHash',$flags)
    $statTable=$inventory.GetType().GetField('_statDefinitionMap',$flags).GetValue($inventory)
    $reader=$table.GetReader();$statReader=$statTable.GetReader();$weaponReader=$weapon.GetReader()
    try {
        $inputs=@($weapon);$sockets=$weapon.TagData.Unk70.GetValue($weaponReader)
        if($sockets){foreach($socket in $sockets.SocketEntries){
            if($socket.SingleInitialItemIndex -ge 0){$inputs+=,$inventory.GetInventoryItem([int]$socket.SingleInitialItemIndex)}
        }}
        $stats=@()
        foreach($inputItem in $inputs){
            $ir=$inputItem.GetReader()
            try {
                $block=$inputItem.TagData.Unk78.GetValue($ir)
                if($block){foreach($stat in $block.InvestmentStats){
                    $definition=$statTable.TagData.StatDefinitions.ElementAt($statReader,[int]$stat.StatTypeIndex)
                    if($definition.StatHash.Hash32 -eq [uint32]3291498656){
                        $stats+=@{inventory_hash=$inputItem.TagData.InventoryItemHash.Hash32;stat_hash=$definition.StatHash.Hash32;value=[int]$stat.Value}
                    }
                }}
            } finally {$ir.Dispose()}
        }
        $scopeIndex=0
        if($stats.Count){$scopeIndex=[int](($stats|Measure-Object -Property value -Maximum).Maximum)}
        if($scopeIndex -lt 0){throw 'Negative source optic selector'}
        $regions=@();$selected=[Collections.Generic.List[object]]::new();$all=@();$unresolved=@()
        $indices=@($weapon.GetArtArrangementIndices())
        if($indices.Count -ne 1){throw 'Weapon requires an explicit class art arrangement selection'}
        $entry=$table.TagData.ArtArrangementEntityAssignments.ElementAt($reader,[int]$indices[0])
        if(!$entry.MultipleEntityAssignments.Count){return $null}
        foreach($group in $entry.MultipleEntityAssignments){
            $body=$group.EntityAssignmentResource.Value;$selector=[long]$body.Unk00;$options=@();$position=0
            foreach($assignment in $body.EntityAssignments){
                $entity=$resolve.Invoke($inventory,@($assignment.EntityAssignmentHash))
                $options+=@{position=$position;assignment=[string]$assignment.EntityAssignmentHash;entity=$(if($entity){[string]$entity.Hash}else{$null})}
                $all+=,$entity;$position++
            }
            $index=$null
            if($options.Count -eq 0){$index=$null}
            elseif($options.Count -eq 1){$index=0}
            elseif($selector -in @(3,17)){$index=$scopeIndex}
            else{$unresolved+=,$selector}
            if($null -ne $index -and $index -ge $options.Count){throw "Optic index $index outside source region $selector ($($options.Count) alternatives)"}
            foreach($option in $options){if($null -eq $index -or $option.position -eq $index){
                if($option.entity){$selected.Add($resolve.Invoke($inventory,@($body.EntityAssignments[$option.position].EntityAssignmentHash)))}
            }}
            $regions+=@{selector=$selector;selected_index=$index;alternatives=$options}
        }
        return @{entities=$selected.ToArray();metadata=@{schema=1;arrangement_index=$indices[0];arrangement_hash=[string]$entry.ArtArrangementHash;
            regions=$regions;scope_stat_inputs=$stats;scope_index=$scopeIndex;unresolved_regions=$unresolved;
            policy='Source ordered optic regions 3/17 use placeholder-1 stat; empty regions add no entity; singleton regions kept; other alternatives unresolved';
            native_execution_verified=$false}}
    } finally {$reader.Dispose();$statReader.Dispose();$weaponReader.Dispose()}
}
