package com.github.houbb.nlp.hanzi.similar.learning;

import org.junit.Assert;
import org.junit.Test;

import java.io.File;

public class WeightConfigTest {

    @Test
    public void defaultConfigTest() {
        WeightConfig config = new WeightConfig();
        Assert.assertEquals(10.0, config.getJiegouRate(), 0.001);
        Assert.assertEquals(8.0, config.getSijiaoRate(), 0.001);
        Assert.assertEquals(6.0, config.getChaiziRate(), 0.001);
        Assert.assertEquals(6.0, config.getBushouRate(), 0.001);
        Assert.assertEquals(2.0, config.getBihuashuRate(), 0.001);
        Assert.assertEquals(1.0, config.getPinyinRate(), 0.001);
        Assert.assertEquals(0, config.getFeedbackCount());
    }

    @Test
    public void customConfigTest() {
        WeightConfig config = new WeightConfig(1, 2, 3, 4, 5, 6);
        Assert.assertEquals(1.0, config.getJiegouRate(), 0.001);
        Assert.assertEquals(2.0, config.getSijiaoRate(), 0.001);
        Assert.assertEquals(3.0, config.getChaiziRate(), 0.001);
        Assert.assertEquals(4.0, config.getBushouRate(), 0.001);
        Assert.assertEquals(5.0, config.getBihuashuRate(), 0.001);
        Assert.assertEquals(6.0, config.getPinyinRate(), 0.001);
    }

    @Test
    public void toArrayTest() {
        WeightConfig config = new WeightConfig(1, 2, 3, 4, 5, 6);
        double[] arr = config.toArray();
        Assert.assertEquals(6, arr.length);
        Assert.assertEquals(1.0, arr[0], 0.001);
        Assert.assertEquals(2.0, arr[1], 0.001);
        Assert.assertEquals(3.0, arr[2], 0.001);
        Assert.assertEquals(4.0, arr[3], 0.001);
        Assert.assertEquals(5.0, arr[4], 0.001);
        Assert.assertEquals(6.0, arr[5], 0.001);
    }

    @Test
    public void getTotalWeightTest() {
        WeightConfig config = new WeightConfig(1, 2, 3, 4, 5, 6);
        Assert.assertEquals(21.0, config.getTotalWeight(), 0.001);
    }

    @Test
    public void ensureNonNegativeTest() {
        WeightConfig config = new WeightConfig(-1, -2, 0, 0.5, -0.1, 1);
        config.ensureNonNegative(0.001);
        Assert.assertTrue(config.getJiegouRate() >= 0.001);
        Assert.assertTrue(config.getSijiaoRate() >= 0.001);
        Assert.assertTrue(config.getChaiziRate() >= 0.001);
        Assert.assertTrue(config.getBushouRate() >= 0.001);
        Assert.assertTrue(config.getBihuashuRate() >= 0.001);
        Assert.assertTrue(config.getPinyinRate() >= 0.001);
    }

    @Test
    public void feedbackCountTest() {
        WeightConfig config = new WeightConfig();
        Assert.assertEquals(0, config.getFeedbackCount());
        config.incrementFeedbackCount();
        Assert.assertEquals(1, config.getFeedbackCount());
        config.setFeedbackCount(100);
        Assert.assertEquals(100, config.getFeedbackCount());
    }

    @Test
    public void saveAndLoadTest() {
        String tempPath = System.getProperty("java.io.tmpdir") + File.separator + "test_weights_" + System.currentTimeMillis() + ".conf";

        WeightConfig original = new WeightConfig(1.5, 2.5, 3.5, 4.5, 5.5, 6.5);
        original.setFeedbackCount(42);
        original.save(tempPath);

        File f = new File(tempPath);
        Assert.assertTrue(f.exists());

        WeightConfig loaded = WeightConfig.load(tempPath);
        Assert.assertEquals(1.5, loaded.getJiegouRate(), 0.001);
        Assert.assertEquals(2.5, loaded.getSijiaoRate(), 0.001);
        Assert.assertEquals(3.5, loaded.getChaiziRate(), 0.001);
        Assert.assertEquals(4.5, loaded.getBushouRate(), 0.001);
        Assert.assertEquals(5.5, loaded.getBihuashuRate(), 0.001);
        Assert.assertEquals(6.5, loaded.getPinyinRate(), 0.001);
        Assert.assertEquals(42, loaded.getFeedbackCount());

        f.delete();
    }

    @Test
    public void loadNonExistentFileTest() {
        WeightConfig config = WeightConfig.load("/nonexistent/path/weights.conf");
        Assert.assertNotNull(config);
        Assert.assertEquals(10.0, config.getJiegouRate(), 0.001);
    }
}
