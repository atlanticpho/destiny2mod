package com.atlanticpho.destiny2mod.difficulty;

/**
 * 拥有光等的敌人接口（整合设计方案 Phase 5）。
 * 自定义敌人实体在 Phase 11 实现本接口；
 * 原版敌对生物通过 Attachment（EnemyAttachmentTypes）提供同等的读写能力。
 */
public interface ILightLevelEntity {
    int getEnemyLightLevel();

    void setEnemyLightLevel(int light);

    EnemyRank getRank();

    void setRank(EnemyRank rank);
}
