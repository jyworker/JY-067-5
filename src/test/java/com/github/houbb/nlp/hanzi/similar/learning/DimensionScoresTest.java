package com.github.houbb.nlp.hanzi.similar.learning;

import org.junit.Assert;
import org.junit.Test;

public class DimensionScoresTest {

    @Test
    public void constructorTest() {
        DimensionScores scores = new DimensionScores(0.1, 0.2, 0.3, 0.4, 0.5, 0.6);
        Assert.assertEquals(0.1, scores.getJiegouScore(), 0.001);
        Assert.assertEquals(0.2, scores.getSijiaoScore(), 0.001);
        Assert.assertEquals(0.3, scores.getChaiziScore(), 0.001);
        Assert.assertEquals(0.4, scores.getBushouScore(), 0.001);
        Assert.assertEquals(0.5, scores.getBihuashuScore(), 0.001);
        Assert.assertEquals(0.6, scores.getPinyinScore(), 0.001);
    }

    @Test
    public void toArrayTest() {
        DimensionScores scores = new DimensionScores(0.1, 0.2, 0.3, 0.4, 0.5, 0.6);
        double[] arr = scores.toArray();
        Assert.assertEquals(6, arr.length);
        Assert.assertEquals(0.1, arr[0], 0.001);
        Assert.assertEquals(0.2, arr[1], 0.001);
        Assert.assertEquals(0.3, arr[2], 0.001);
        Assert.assertEquals(0.4, arr[3], 0.001);
        Assert.assertEquals(0.5, arr[4], 0.001);
        Assert.assertEquals(0.6, arr[5], 0.001);
    }

    @Test
    public void computeWeightedSimilarityEqualWeightsTest() {
        WeightConfig config = new WeightConfig(1, 1, 1, 1, 1, 1);
        DimensionScores scores = new DimensionScores(1.0, 1.0, 1.0, 1.0, 1.0, 1.0);
        double similarity = scores.computeWeightedSimilarity(config);
        Assert.assertEquals(1.0, similarity, 0.001);
    }

    @Test
    public void computeWeightedSimilarityZeroScoresTest() {
        WeightConfig config = new WeightConfig(10, 8, 6, 6, 2, 1);
        DimensionScores scores = new DimensionScores(0, 0, 0, 0, 0, 0);
        double similarity = scores.computeWeightedSimilarity(config);
        Assert.assertEquals(0.0, similarity, 0.001);
    }

    @Test
    public void computeWeightedSimilarityPartialTest() {
        WeightConfig config = new WeightConfig(10, 0, 0, 0, 0, 0);
        DimensionScores scores = new DimensionScores(0.5, 1.0, 1.0, 1.0, 1.0, 1.0);
        double similarity = scores.computeWeightedSimilarity(config);
        Assert.assertEquals(0.5, similarity, 0.001);
    }

    @Test
    public void computeWeightedSimilarityDefaultWeightsTest() {
        WeightConfig config = new WeightConfig();
        DimensionScores scores = new DimensionScores(1.0, 1.0, 0.0, 0.0, 0.0, 0.0);
        double similarity = scores.computeWeightedSimilarity(config);
        double expected = (10 * 1 + 8 * 1) / (10.0 + 8 + 6 + 6 + 2 + 1);
        Assert.assertEquals(expected, similarity, 0.001);
    }

    @Test
    public void toStringTest() {
        DimensionScores scores = new DimensionScores(0.1234, 0.5, 0, 1.0, 0.3333, 0.9999);
        String str = scores.toString();
        Assert.assertNotNull(str);
        Assert.assertTrue(str.contains("jiegou=0.1234"));
        Assert.assertTrue(str.contains("sijiao=0.5000"));
        Assert.assertTrue(str.contains("pinyin=0.9999"));
    }
}
