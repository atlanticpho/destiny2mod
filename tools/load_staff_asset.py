from pathlib import Path
p=Path('src/main/java/com/atlanticpho/destiny2mod/client/render/armor/ArmorArtAssets.java');s=p.read_text();a=s.index('        for(String set:');b=s.index('                try(var reader=',a)
s=s[:a]+'''        var keys=new ArrayList<String>();keys.add("arc_staff/model");
        for(String set:List.of("techsec","brave_titan","wise_warlock","daring_hunter","actium_war_rig"))for(String sex:List.of("male","female"))for(String part:List.of("helmet","chest","gauntlets","legs","class_item"))if(!set.equals("actium_war_rig")||part.equals("chest"))keys.add(set+"/"+sex+"/"+part);
        for(String key:keys){
'''+s[b:];p.write_text(s)
