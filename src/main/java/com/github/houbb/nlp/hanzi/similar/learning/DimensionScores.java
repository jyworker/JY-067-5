package com.github.houbb.nlp.hanzi.similar.learning;

public class DimensionScores {

    private final double jiegouScore;
    private final double sijiaoScore;
    private final double chaiziScore;
    private final double bushouScore;
    private final double bihuashuScore;
    private final double pinyinScore;

    public DimensionScores(double jiegouScore, double sijiaoScore, double chaiziScore,
                           double bushouScore, double bihuashuScore, double pinyinScore) {
        this.jiegouScore = jiegouScore;
        this.sijiaoScore = sijiaoScore;
        this.chaiziScore = chaiziScore;
        this.bushouScore = bushouScore;
        this.bihuashuScore = bihuashuScore;
        this.pinyinScore = pinyinScore;
    }

    public double[] toArray() {
        return new double[]{jiegouScore, sijiaoScore, chaiziScore, bushouScore, bihuashuScore, pinyinScore};
    }

    public double computeWeightedSimilarity(WeightConfig config) {
        double[] weights = config.toArray();
        double[] scores = toArray();

        double weightedSum = 0;
        double totalWeight = 0;
        for (int i = 0; i < 6; i++) {
            weightedSum += weights[i] * scores[i];
            totalWeight += weights[i];
        }

        if (totalWeight <= 0) {
            return 0;
        }
        return weightedSum / totalWeight;
    }

    public double getJiegouScore() {
        return jiegouScore;
    }

    public double getSijiaoScore() {
        return sijiaoScore;
    }

    public double getChaiziScore() {
        return chaiziScore;
    }

    public double getBushouScore() {
        return bushouScore;
    }

    public double getBihuashuScore() {
        return bihuashuScore;
    }

    public double getPinyinScore() {
        return pinyinScore;
    }

    @Override
    public String toString() {
        return "DimensionScores{" +
                "jiegou=" + String.format("%.4f", jiegouScore) +
                ", sijiao=" + String.format("%.4f", sijiaoScore) +
                ", chaizi=" + String.format("%.4f", chaiziScore) +
                ", bushou=" + String.format("%.4f", bushouScore) +
                ", bihuashu=" + String.format("%.4f", bihuashuScore) +
                ", pinyin=" + String.format("%.4f", pinyinScore) +
                '}';
    }
}
