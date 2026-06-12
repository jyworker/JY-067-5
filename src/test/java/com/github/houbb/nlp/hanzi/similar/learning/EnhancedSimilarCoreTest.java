package com.github.houbb.nlp.hanzi.similar.learning;

import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.bs.HanziSimilarBs;
import com.github.houbb.nlp.hanzi.similar.util.HanziSimilarHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class EnhancedSimilarCoreTest {

    private EnhancedSimilarCore core;
    private IHanziSimilarContext context;

    @Before
    public void setup() {
        core = new EnhancedSimilarCore();
        HanziSimilarBs bs = HanziSimilarBs.newInstance().init();
        context = getContextFromBs(bs);
    }

    private IHanziSimilarContext getContextFromBs(HanziSimilarBs bs) {
        try {
            java.lang.reflect.Field field = HanziSimilarBs.class.getDeclaredField("context");
            field.setAccessible(true);
            return (IHanziSimilarContext) field.get(bs);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void computeDimensionScoresSimilarCharsTest() {
        DimensionScores scores = core.computeDimensionScores(context, "大", "太");

        Assert.assertEquals(1.0, scores.getJiegouScore(), 0.001);
        Assert.assertEquals(0.6, scores.getSijiaoScore(), 0.001);
        Assert.assertTrue(scores.getBihuashuScore() > 0.5);
    }

    @Test
    public void computeDimensionScoresDifferentCharsTest() {
        DimensionScores scores = core.computeDimensionScores(context, "汉", "英");

        Assert.assertTrue(scores.getJiegouScore() <= 1.0);
        Assert.assertTrue(scores.getSijiaoScore() < 0.5);
        Assert.assertTrue(scores.getPinyinScore() == 0);
    }

    @Test
    public void sameCharacterTest() {
        DimensionScores scores = core.computeDimensionScores(context, "中", "中");

        Assert.assertEquals(1.0, scores.getJiegouScore(), 0.001);
        Assert.assertEquals(1.0, scores.getSijiaoScore(), 0.001);
        Assert.assertEquals(1.0, scores.getBushouScore(), 0.001);
        Assert.assertEquals(1.0, scores.getBihuashuScore(), 0.001);
        Assert.assertEquals(1.0, scores.getPinyinScore(), 0.001);
        Assert.assertTrue(scores.getChaiziScore() > 0.9);
    }

    @Test
    public void consistencyWithOriginalSimilarityTest() {
        char c1 = '末';
        char c2 = '未';

        double originalSimilarity = HanziSimilarHelper.similar(c1, c2);

        SelfLearningHanziSimilarBs bs = SelfLearningHanziSimilarBs.newInstance()
                .autoSave(false)
                .init();
        double newSimilarity = bs.similar(c1, c2);

        Assert.assertEquals(originalSimilarity, newSimilarity, 0.001);
    }

    @Test
    public void allDimensionScoresRangeTest() {
        String[][] testPairs = {
                {"末", "未"},
                {"人", "入"},
                {"己", "已"},
                {"汉", "英"},
                {"中", "国"},
                {"爱", "受"},
                {"木", "本"},
                {"大", "太"}
        };

        for (String[] pair : testPairs) {
            DimensionScores scores = core.computeDimensionScores(context, pair[0], pair[1]);
            double[] arr = scores.toArray();

            for (int i = 0; i < 6; i++) {
                Assert.assertTrue("Score " + i + " for " + pair[0] + "," + pair[1]
                                + " should be >= 0, but was " + arr[i],
                        arr[i] >= -0.001);
                Assert.assertTrue("Score " + i + " for " + pair[0] + "," + pair[1]
                                + " should be <= 1, but was " + arr[i],
                        arr[i] <= 1.001);
            }
        }
    }

    @Test
    public void structureScoreTest() {
        DimensionScores sameStructure = core.computeDimensionScores(context, "他", "你");
        Assert.assertEquals(1.0, sameStructure.getJiegouScore(), 0.001);

        DimensionScores diffStructure = core.computeDimensionScores(context, "他", "思");
        Assert.assertEquals(0.0, diffStructure.getJiegouScore(), 0.001);
    }

    @Test
    public void pinyinScoreTest() {
        DimensionScores samePinyin = core.computeDimensionScores(context, "他", "她");
        Assert.assertEquals(1.0, samePinyin.getPinyinScore(), 0.001);

        DimensionScores diffPinyin = core.computeDimensionScores(context, "他", "我");
        Assert.assertEquals(0.0, diffPinyin.getPinyinScore(), 0.001);
    }

    @Test
    public void bushouScoreTest() {
        DimensionScores sameBushou = core.computeDimensionScores(context, "他", "你");
        Assert.assertEquals(1.0, sameBushou.getBushouScore(), 0.001);

        DimensionScores diffBushou = core.computeDimensionScores(context, "他", "她");
        Assert.assertEquals(0.0, diffBushou.getBushouScore(), 0.001);
    }

    @Test
    public void bihuashuScoreTest() {
        DimensionScores sameStrokes = core.computeDimensionScores(context, "他", "们");
        Assert.assertEquals(1.0, sameStrokes.getBihuashuScore(), 0.001);

        DimensionScores diffStrokes = core.computeDimensionScores(context, "一", "齉");
        Assert.assertTrue(diffStrokes.getBihuashuScore() < 0.1);
    }

    @Test
    public void sijiaoScoreTest() {
        DimensionScores partialSijiao = core.computeDimensionScores(context, "大", "太");
        Assert.assertEquals(0.6, partialSijiao.getSijiaoScore(), 0.001);

        DimensionScores sameSijiao = core.computeDimensionScores(context, "土", "士");
        Assert.assertEquals(1.0, sameSijiao.getSijiaoScore(), 0.001);

        DimensionScores sameChar = core.computeDimensionScores(context, "中", "中");
        Assert.assertEquals(1.0, sameChar.getSijiaoScore(), 0.001);
    }
}
