# 枪械与收藏贴图构建

原始 PNG 和模型保留在 src/main/resources。src/optimized/resources 是随工程维护的运行资源，普通构建无需访问设计档案。Gradle 按 outputs.json 和 replaced.txt 选择每个路径的实际版本。assets.json 记录原始摘要、构建参数及运行摘要。

重新生成需要 Pillow 12.3.0、ispc_texcomp 1.0.1 和 docs/bundled-delivery-assets.json 指向的原生装饰 DDS。使用 Python 3.11 或更高版本，在工程根目录执行以下命令。

```powershell
python -B tools/texture_delivery/compile_textures.py
python -B tools/texture_delivery/metadata.py
.\gradlew.bat jar
python -B tools/texture_delivery/verify.py build/libs/destiny2mod-1.0.0.jar
python -B tools/verify_bundled_delivery_assets.py --jar build/libs/destiny2mod-1.0.0.jar
```

recipe.json 只控制离线转换。新图集需要同时确认通道语义、分区边界、UV、贴花和材质引用。变更编解码算法后应针对受影响的条目更新构建参数，使旧缓存失效。每次打包检查原图摘要和输出摘要。

武器静态 DDS 通过现有 weapon_body_mips 索引读取。游戏保留逻辑 PNG 名称，优先使用真实资源包提供的 PNG。原生装饰直接保留输入 DDS 的全部 mip。动态写入的材质按实例从只读 BC 纹理生成 RGBA8 表面，释放时跟随原材质所有者。CPU 染色解码只处理离线编译器输出的 BC4 和 BC7 单子集格式。

实机测试使用 runCollectionBatchSmoke 的隐藏窗口保护和 -PtextureProbe。报告目录的上一级需提供 installed.json、fixtures.txt 和 ornaments.txt，两个文本文件逐行列出测试对象。测试清单仅供 gameTest 使用。

## 模型基础色的 BC7 构建

在原有贴图编译完成后，从工程根目录运行。需要 Pillow、numpy、ispc_texcomp 1.0.1 和 texture2ddecoder 1.0.6。

```powershell
python -B tools/texture_delivery/model_blocks.py
python -B tools/texture_delivery/model_blocks.py --verify
```

`src/modelBlocks/index.json` 记录每个逻辑路径实际采用的 PNG 摘要、尺寸、编码结果和未转换原因。普通构建按该清单收集 `src/modelBlocks/resources` 中的 DDS。文件名取自原图内容摘要。重复的逻辑引用共用一个输出。新输入变更后需重跑上述命令，检查旧清单差异，确认没有引用后再移除失效文件。

只转换模型的普通颜色或发光输入。全程保持原始尺寸、单层采样、线性 RGBA 读取约定及元数据，不为单层输入生成新 mip。模型按实际引用加载，清单包含的候选不会因此被全部预载。装备的 Iris 法线和材质属性图、技能控制图、签名验证的原生材质和体积数据沿用原路径。

离线按每张图逐像素比较 alpha，任何差异都保留 PNG。可见 RGB 的通道均方根误差需不超过 4，单通道最大误差不超过 64，误差大于 24 的通道占比不超过 0.2%。这是当前项目采用的筛选标准。高反差区另试分区和透明区颜色延展，保持原 alpha。通过筛选的 BC7 仍是有损压缩，不能据此证明所有光影包视觉一致。

已转换的 PNG 只作为制作输入。发行和开发资源统一使用 `model_blocks/index.tsv`，按逻辑路径指向全尺寸 DDS。普通颜色使用 BC7。NPC 发光遮罩按 `npc_emission` 定义单独识别，以无损 R8 保存原始红通道，加载时按原来的 sRGB 曲线计算亮度。敌方首次显示用的单级小图按游戏的 STB 算法从原图直接生成，以独立 RGBA8 DDS 保存，不从有损 BC7 再次缩小。外部资源包仍按原路径提供 PNG、`.png.mcmeta` 或光影伴随贴图。更换资源包后重新解析，移除覆盖后回到内置 DDS。

完成 BC7 编码后，在 Java 21 下运行以下命令。`$stbClasspath` 包含工程对应的 LWJGL core、STB 和两者的平台本机库。新发行包可用最后一条命令检查内容摘要、缺失文件和重复 PNG。

```powershell
python -B tools/texture_delivery/model_delivery.py --classpath "$stbClasspath"
python -B tools/texture_delivery/model_delivery.py --verify
python -B tools/texture_delivery/model_delivery.py --verify --jar "$jar"
```
