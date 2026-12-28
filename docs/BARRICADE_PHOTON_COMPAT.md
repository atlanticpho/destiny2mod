# Photon 屏障兼容与滑铲延时

2026-09-10

## 本机证据

检查了游戏实例 `E:/minecraft/.minecraft/versions/1.21.1-NeoForge_21.1.233`。
Iris 配置选中 `photon_v1.3a + Clrwl_1.0.5.zip`，读取时 enableShaders=false；日志记录该包曾加载。
该包 shaders.properties 在 MC_VERSION < 12111 时禁用 gbuffers_entities_translucent，并设置 gbuffers_entities 的 blend=off，实体回退使用 gbuffers_all_solid。其 gbuffers_textured 使用 gbuffers_all_translucent，配置 colortex13 的预乘透明混合。这解释了旧实体绘制路径与该包的兼容风险，尚未通过游戏运行时捕获验证最终原因。

## 改动

- 增加独立的粒子顶点格式和 GameRenderer.getParticleShader 材质，透明混合、双面、只写颜色、保留深度测试，采用粒子输出目标。目标是使用光影的粒子/通用透明路径，避免实体不透明回退。
- `config/destiny2mod-render.toml` 的 `[render] BarricadeParticleMaterial = true` 默认开启；设为 false 可回退原实体材质。没有修改用户的光影 ZIP 或全局光影配置。
- 屏障局部中心比左右边缘向外突出 0.16 格，并按实体完整 yaw 旋转；不再只区分 X/Z 轴，修复南北/东西方向丢失。圆角外形保留。
- 滑铲最低触发速度 0.10 → 0.06 格/tick，减速周期 18 → 28 tick（约 0.9 → 1.4 秒），初速保持 0.68。名义滑行距离随之从约 8 格增至约 12.6 格。
- 动画时长同步为 28 tick，起身前隐藏第一人称腿部的现有逻辑继续适用。

## 验证边界

构建、滑铲阈值与减速曲线、真实动作时间轴、四向曲面方向、屏障几何检查通过。没有启动游戏；Photon 开启后的透明表现，以及其他光影包的兼容性仍需用户验收，不能保证所有光影包通用。
