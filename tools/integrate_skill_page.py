from pathlib import Path
r=Path('src/main/java/com/atlanticpho/destiny2mod')
def e(f,a,b):
 p=r/f;s=p.read_text(encoding='utf-8');assert a in s,(f,a);p.write_text(s.replace(a,b),encoding='utf-8')
e('network/NetworkHandler.java','registrar.playToClient(ArcVisualPacket.TYPE','registrar.playToServer(SkillSelectionPacket.TYPE,SkillSelectionPacket.STREAM_CODEC,SkillSelectionPacket::handle);\n        registrar.playToClient(SkillLoadoutPacket.TYPE,SkillLoadoutPacket.STREAM_CODEC,SkillLoadoutPacket::handle);\n        registrar.playToClient(ArcVisualPacket.TYPE')
e('ability/GuardianAbilities.java','FistsAbilities.sync(p);','GuardianSkillSelection.sync(p);\n        FistsAbilities.sync(p);')
e('Destiny2ModClient.java','static void onRegisterKeyMappings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {','static void onRegisterKeyMappings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {\n        event.register(com.atlanticpho.destiny2mod.client.GuardianSkillClient.KEY);')
