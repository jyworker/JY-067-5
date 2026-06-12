/**
 * 动态权重自学习汉字相似度系统
 *
 * <p>通过用户反馈自动调整六维度权重，采用在线梯度下降算法，
 * 使预测相似度逐步逼近标注值（0 或 1），并持久化权重到配置文件。</p>
 *
 * <p>核心组件：</p>
 * <ul>
 *   <li>{@link com.github.houbb.nlp.hanzi.similar.learning.WeightConfig} - 权重配置模型</li>
 *   <li>{@link com.github.houbb.nlp.hanzi.similar.learning.WeightUpdater} - 梯度下降权重更新器</li>
 *   <li>{@link com.github.houbb.nlp.hanzi.similar.learning.DimensionScores} - 维度分数容器</li>
 *   <li>{@link com.github.houbb.nlp.hanzi.similar.learning.EnhancedSimilarCore} - 增强版相似度计算核心</li>
 *   <li>{@link com.github.houbb.nlp.hanzi.similar.learning.SelfLearningHanziSimilarBs} - 自学习引导类（入口）</li>
 * </ul>
 *
 * @since 1.5.0
 * @author binbin.hou
 */
package com.github.houbb.nlp.hanzi.similar.learning;
