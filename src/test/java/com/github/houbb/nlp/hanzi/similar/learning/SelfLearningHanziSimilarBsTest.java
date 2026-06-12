package com.github.houbb.nlp.hanzi.similar.learning;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

public class SelfLearningHanziSimilarBsTest {

    private String testConfigPath;

    @Before
    public void setup() {
        testConfigPath = System.getProperty("java.io.tmpdir") + File.separator
                + "test_sl_weights_" + System.currentTimeMillis() + ".conf";
    }

    @Test
    public void basicSimilarityTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .init();

        double rate = bs.similar('末', '未');
        Assert.assertTrue(rate > 0.8);

        double sameRate = bs.similar('汉', '汉');
        Assert.assertEquals(1.0, sameRate, 0.001);
    }

    @Test
    public void dimensionScoresTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .init();

        DimensionScores scores = bs.getDimensionScores('末', '未');
        Assert.assertNotNull(scores);

        double jiegou = scores.getJiegouScore();
        double sijiao = scores.getSijiaoScore();
        double bihuashu = scores.getBihuashuScore();

        Assert.assertTrue(jiegou >= 0 && jiegou <= 1);
        Assert.assertTrue(sijiao >= 0 && sijiao <= 1);
        Assert.assertTrue(bihuashu >= 0 && bihuashu <= 1);
    }

    @Test
    public void isSimilarTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .classificationThreshold(0.5)
                .init();

        Assert.assertTrue(bs.isSimilar('末', '未'));
        Assert.assertFalse(bs.isSimilar('汉', '英'));
    }

    @Test
    public void feedbackTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(false)
                .learningRate(0.5)
                .init();

        double before = bs.similar('木', '本');
        Assert.assertEquals(0, bs.getFeedbackCount());

        WeightUpdater.UpdateResult result = bs.feedback('木', '本', true);
        Assert.assertNotNull(result);
        Assert.assertEquals(1, bs.getFeedbackCount());

        double after = bs.similar('木', '本');
        Assert.assertTrue(after > before);

        result = bs.feedback('木', '本', false);
        double afterNegative = bs.similar('木', '本');
        Assert.assertTrue(afterNegative < after);
        Assert.assertEquals(2, bs.getFeedbackCount());
    }

    @Test
    public void continuousLearningTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(false)
                .learningRate(1.0)
                .init();

        double initialSim = bs.similar('木', '本');

        for (int i = 0; i < 100; i++) {
            bs.feedback('木', '本', true);
        }

        double learnedSim = bs.similar('木', '本');
        Assert.assertTrue("Similarity should increase after positive feedback", learnedSim > initialSim);
        Assert.assertEquals(100, bs.getFeedbackCount());

        WeightConfig config = bs.getWeightConfig();
        Assert.assertNotEquals("Weights should change after learning",
                10.0, config.getJiegouRate(), 0.001);
    }

    @Test
    public void autoSaveTest() {
        File f = new File(testConfigPath);
        if (f.exists()) f.delete();

        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(true)
                .init();

        Assert.assertFalse(f.exists());

        bs.feedback('木', '本', true);
        Assert.assertTrue(f.exists());

        SelfLearningHanziSimilarBs bs2 = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(false)
                .init();

        Assert.assertEquals(1, bs2.getFeedbackCount());

        f.delete();
    }

    @Test
    public void manualSaveLoadTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(false)
                .init();

        bs.feedback('木', '本', true);
        bs.feedback('木', '本', true);
        bs.saveWeights();

        WeightConfig savedConfig = bs.getWeightConfig();

        SelfLearningHanziSimilarBs bs2 = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(false)
                .init();

        Assert.assertEquals(savedConfig.getJiegouRate(), bs2.getWeightConfig().getJiegouRate(), 0.001);
        Assert.assertEquals(savedConfig.getFeedbackCount(), bs2.getFeedbackCount());

        new File(testConfigPath).delete();
    }

    @Test
    public void resetWeightsTest() {
        File f = new File(testConfigPath);
        if (f.exists()) f.delete();

        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .configPath(testConfigPath)
                .autoSave(false)
                .learningRate(1.0)
                .init();

        for (int i = 0; i < 50; i++) {
            bs.feedback('大', '太', true);
        }

        double beforeReset = bs.similar('大', '太');
        WeightConfig beforeConfig = bs.getWeightConfig();
        Assert.assertNotEquals(10.0, beforeConfig.getJiegouRate(), 0.001);

        bs.resetWeights();
        WeightConfig afterConfig = bs.getWeightConfig();

        Assert.assertEquals(10.0, afterConfig.getJiegouRate(), 0.001);
        Assert.assertEquals(8.0, afterConfig.getSijiaoRate(), 0.001);
        Assert.assertEquals(0, afterConfig.getFeedbackCount());

        double afterReset = bs.similar('大', '太');
        Assert.assertNotEquals(beforeReset, afterReset, 0.001);
    }

    @Test
    public void similarListTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .init();

        java.util.List<String> list = bs.similarList('爱');
        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
        Assert.assertEquals(10, list.size());

        java.util.List<String> smallList = bs.similarList('爱', 3);
        Assert.assertEquals(3, smallList.size());
    }

    @Test
    public void sameCharFeedbackTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .init();

        WeightUpdater.UpdateResult result = bs.feedback('汉', '汉', true);
        Assert.assertNull(result);
        Assert.assertEquals(0, bs.getFeedbackCount());
    }

    @Test
    public void doubleFeedbackLabelTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .learningRate(0.5)
                .init();

        double before = bs.similar('木', '本');

        WeightUpdater.UpdateResult result = bs.feedback('木', '本', 0.8);
        Assert.assertNotNull(result);
        Assert.assertEquals(0.8, result.getActual(), 0.001);

        double after = bs.similar('木', '本');
        if (before < 0.8) {
            Assert.assertTrue(after > before);
        } else {
            Assert.assertTrue(after < before);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidFeedbackLabelTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .init();

        bs.feedback('人', '入', 1.5);
    }

    @Test
    public void gettersTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(true)
                .classificationThreshold(0.7)
                .init();

        Assert.assertTrue(bs.isAutoSave());
        Assert.assertEquals(0.7, bs.getClassificationThreshold(), 0.001);
        Assert.assertNotNull(bs.getWeightConfig());
    }

    @Test
    public void learningRateUpdateTest() {
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .learningRate(0.1)
                .minWeight(0.01)
                .init();

        bs.feedback('木', '本', true);
        Assert.assertEquals(1, bs.getFeedbackCount());
    }

    @Test
    public void customWeightConfigTest() {
        WeightConfig customConfig = new WeightConfig(20, 16, 12, 12, 4, 2);
        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .weightConfig(customConfig)
                .init();

        Assert.assertEquals(20.0, bs.getWeightConfig().getJiegouRate(), 0.001);
        Assert.assertEquals(16.0, bs.getWeightConfig().getSijiaoRate(), 0.001);
    }
}
