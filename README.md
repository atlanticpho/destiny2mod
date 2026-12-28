# 当前工程与制作工作区

本目录只保留 MOD 源码、运行时资源、必要工具和当前 Gradle 构建输出。美术、研究、验证环境及历史构建已迁到 `E:\destiny2mod-workspace`。

- 目录规则见 [AGENTS.md](AGENTS.md)。
- 原生 DLL 源码：`src/main/cpp/solar_math`。
- Windows 构建入口：`scripts/build-windows.ps1`；需要兼容依赖时保留原有 `-PplayerAnimatorCompat` 参数。
- Gradle 工作区位置由 `-PdestinyWorkspace` 或 `DESTINY2_WORKSPACE` 指定，默认是工程同级的 `destiny2mod-workspace`。
- Python 旧数据路径通过 `tools/workspace_paths.py` 解析；不再新建 `build/日期研究目录` 或 `build/冻结版本`。
- 迁移映射、原脚本和核验记录：`E:\destiny2mod-workspace\migration\20261019`。迁移未执行删除清理。

---


Installation information
=======

This template repository can be directly cloned to get you started with a new
mod. Simply create a new repository cloned from this one, by following the
instructions provided by [GitHub](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-repository-from-a-template).

Once you have your clone, simply open the repository in the IDE of your choice. The usual recommendation for an IDE is either IntelliJ IDEA or Eclipse.

If at any point you are missing libraries in your IDE, or you've run into problems you can
run `gradlew --refresh-dependencies` to refresh the local cache. `gradlew clean` to reset everything 
{this does not affect your code} and then start the process again.

Mapping Names:
============
By default, the MDK is configured to use the official mapping names from Mojang for methods and fields 
in the Minecraft codebase. These names are covered by a specific license. All modders should be aware of this
license. For the latest license text, refer to the mapping file itself, or the reference copy here:
https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

Additional Resources: 
==========
Community Documentation: https://docs.neoforged.net/  
NeoForged Discord: https://discord.neoforged.net/
