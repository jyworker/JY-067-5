package com.github.houbb.nlp.hanzi.similar.learning;

import org.junit.Assert;
import org.junit.Test;

public class WeightUpdaterTest {

    @Test
    public void defaultConstructorTest() {
        WeightUpdater updater = new WeightUpdater();
        Assert.assertEquals(WeightUpdater.DEFAULT_LEARNING_RATE, updater.getLearningRate(), 0.001);
        Assert.assertEquals(WeightUpdater.DEFAULT_MIN_WEIGHT, updater.getMinWeight(), 0.001);
    }

    @Test
    public void customConstructorTest() {
        WeightUpdater updater = new WeightUpdater(0.5, 0.01);
        Assert.assertEquals(0.5, updater.getLearningRate(), 0.001);
        Assert.assertEquals(0.01, updater.getMinWeight(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidLearningRateTest() {
        new WeightUpdater(0, 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeMinWeightTest() {
        new WeightUpdater(0.1, -0.01);
    }

    @Test
    public void updateWithPositiveFeedbackTest() {
        WeightConfig config = new WeightConfig(1, 1, 1, 1, 1, 1);
        DimensionScores scores = new DimensionScores(1.0, 0.5, 0.0, 0.0, 0.0, 0.0);
        WeightUpdater updater = new WeightUpdater(0.1, 0.001);

        double oldSimilarity = scores.computeWeightedSimilarity(config);
        Assert.assertEquals(0.25, oldSimilarity, 0.001);

        WeightUpdater.UpdateResult result = updater.updateWeights(config, scores, true);

        Assert.assertEquals(0.25, result.getPredicted(), 0.001);
        Assert.assertEquals(1.0, result.getActual(), 0.001);
        Assert.assertEquals(-0.75, result.getError(), 0.001);
        Assert.assertTrue(result.getLoss() > 0);

        double newSimilarity = scores.computeWeightedSimilarity(config);
        Assert.assertTrue(newSimilarity > oldSimilarity);
        Assert.assertTrue(config.getJiegouRate() > 1.0);
        Assert.assertTrue(config.getSijiaoRate() > 1.0);
    }

    @Test
    public void updateWithNegativeFeedbackTest() {
        WeightConfig config = new WeightConfig(10, 1, 1, 1, 1, 1);
        DimensionScores scores = new DimensionScores(1.0, 0.5, 0.5, 0.5, 0.5, 0.5);
        WeightUpdater updater = new WeightUpdater(0.5, 0.001);

        double oldSimilarity = scores.computeWeightedSimilarity(config);
        Assert.assertTrue(oldSimilarity > 0.8);

        WeightUpdater.UpdateResult result = updater.updateWeights(config, scores, false);

        Assert.assertEquals(0.0, result.getActual(), 0.001);
        Assert.assertTrue(result.getError() > 0);

        double newSimilarity = scores.computeWeightedSimilarity(config);
        Assert.assertTrue(newSimilarity < oldSimilarity);
        Assert.assertTrue(config.getJiegouRate() < 10.0);
    }

    @Test
    public void weightClippingTest() {
        WeightConfig config = new WeightConfig(0.01, 0.01, 0.01, 0.01, 0.01, 0.01);
        DimensionScores scores = new DimensionScores(1.0, 1.0, 1.0, 1.0, 1.0, 1.0);
        WeightUpdater updater = new WeightUpdater(1.0, 0.001);

        for (int i = 0; i < 100; i++) {
            updater.updateWeights(config, scores, false);
        }

        double[] weights = config.toArray();
        for (double w : weights) {
            Assert.assertTrue(w >= 0.001);
        }
    }

    @Test
    public void feedbackCountIncrementTest() {
        WeightConfig config = new WeightConfig();
        DimensionScores scores = new DimensionScores(1.0, 0.5, 0.0, 0.0, 0.0, 0.0);
        WeightUpdater updater = new WeightUpdater();

        Assert.assertEquals(0, config.getFeedbackCount());
        updater.updateWeights(config, scores, true);
        Assert.assertEquals(1, config.getFeedbackCount());
        updater.updateWeights(config, scores, false);
        Assert.assertEquals(2, config.getFeedbackCount());
    }

    @Test
    public void convergenceTest() {
        WeightConfig config = new WeightConfig(1, 1, 1, 1, 1, 1);
        DimensionScores scores = new DimensionScores(1.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        WeightUpdater updater = new WeightUpdater(0.5, 0.001);

        for (int i = 0; i < 100; i++) {
            updater.updateWeights(config, scores, true);
        }

        double finalSimilarity = scores.computeWeightedSimilarity(config);
        Assert.assertTrue(finalSimilarity > 0.9);
    }

    @Test
    public void booleanFeedbackTest() {
        WeightConfig config = new WeightConfig();
        DimensionScores scores = new DimensionScores(0.5, 0.5, 0.5, 0.5, 0.5, 0.5);
        WeightUpdater updater = new WeightUpdater();

        WeightUpdater.UpdateResult r1 = updater.updateWeights(config, scores, true);
        Assert.assertEquals(1.0, r1.getActual(), 0.001);

        WeightUpdater.UpdateResult r2 = updater.updateWeights(config, scores, false);
        Assert.assertEquals(0.0, r2.getActual(), 0.001);
    }
}
