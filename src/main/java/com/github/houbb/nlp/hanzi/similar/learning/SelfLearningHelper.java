package com.github.houbb.nlp.hanzi.similar.learning;

public final class SelfLearningHelper {

    private SelfLearningHelper() {
    }

    private static final SelfLearningHanziSimilarBs DEFAULT_INSTANCE =
            SelfLearningHanziSimilarBs.newInstance().init();

    public static double similar(char hanziOne, char hanziTwo) {
        return DEFAULT_INSTANCE.similar(hanziOne, hanziTwo);
    }

    public static boolean isSimilar(char hanziOne, char hanziTwo) {
        return DEFAULT_INSTANCE.isSimilar(hanziOne, hanziTwo);
    }

    public static DimensionScores getDimensionScores(char hanziOne, char hanziTwo) {
        return DEFAULT_INSTANCE.getDimensionScores(hanziOne, hanziTwo);
    }

    public static WeightUpdater.UpdateResult feedback(char hanziOne, char hanziTwo, boolean isSimilar) {
        return DEFAULT_INSTANCE.feedback(hanziOne, hanziTwo, isSimilar);
    }

    public static WeightUpdater.UpdateResult feedback(char hanziOne, char hanziTwo, double similarityLabel) {
        return DEFAULT_INSTANCE.feedback(hanziOne, hanziTwo, similarityLabel);
    }

    public static void saveWeights() {
        DEFAULT_INSTANCE.saveWeights();
    }

    public static void loadWeights() {
        DEFAULT_INSTANCE.loadWeights();
    }

    public static void resetWeights() {
        DEFAULT_INSTANCE.resetWeights();
    }

    public static WeightConfig getWeightConfig() {
        return DEFAULT_INSTANCE.getWeightConfig();
    }

    public static int getFeedbackCount() {
        return DEFAULT_INSTANCE.getFeedbackCount();
    }
}
