package com.github.houbb.nlp.hanzi.similar.learning;

public class WeightUpdater {

    public static final double DEFAULT_LEARNING_RATE = 0.1;
    public static final double DEFAULT_MIN_WEIGHT = 0.001;

    private final double learningRate;
    private final double minWeight;

    public WeightUpdater() {
        this(DEFAULT_LEARNING_RATE, DEFAULT_MIN_WEIGHT);
    }

    public WeightUpdater(double learningRate, double minWeight) {
        if (learningRate <= 0) {
            throw new IllegalArgumentException("Learning rate must be positive");
        }
        if (minWeight < 0) {
            throw new IllegalArgumentException("Min weight must be non-negative");
        }
        this.learningRate = learningRate;
        this.minWeight = minWeight;
    }

    public UpdateResult updateWeights(WeightConfig config, DimensionScores scores, boolean isSimilar) {
        double yTrue = isSimilar ? 1.0 : 0.0;
        return updateWeights(config, scores, yTrue);
    }

    public UpdateResult updateWeights(WeightConfig config, DimensionScores scores, double yTrue) {
        double[] weights = config.toArray();
        double[] scoresArr = scores.toArray();

        double yPred = scores.computeWeightedSimilarity(config);

        double error = yPred - yTrue;
        double totalWeight = config.getTotalWeight();

        if (totalWeight <= 0) {
            return new UpdateResult(yPred, yTrue, weights, weights, error, 0);
        }

        double weightedSum = 0;
        for (int i = 0; i < 6; i++) {
            weightedSum += weights[i] * scoresArr[i];
        }

        double[] gradients = new double[6];
        double[] newWeights = new double[6];

        for (int i = 0; i < 6; i++) {
            gradients[i] = error * (scoresArr[i] * totalWeight - weightedSum) / (totalWeight * totalWeight);
            newWeights[i] = weights[i] - learningRate * gradients[i];
            newWeights[i] = Math.max(newWeights[i], minWeight);
        }

        config.setJiegouRate(newWeights[0]);
        config.setSijiaoRate(newWeights[1]);
        config.setChaiziRate(newWeights[2]);
        config.setBushouRate(newWeights[3]);
        config.setBihuashuRate(newWeights[4]);
        config.setPinyinRate(newWeights[5]);
        config.incrementFeedbackCount();

        double loss = 0.5 * error * error;

        return new UpdateResult(yPred, yTrue, weights, newWeights, error, loss);
    }

    public double getLearningRate() {
        return learningRate;
    }

    public double getMinWeight() {
        return minWeight;
    }

    public static class UpdateResult {
        private final double predicted;
        private final double actual;
        private final double[] oldWeights;
        private final double[] newWeights;
        private final double error;
        private final double loss;

        public UpdateResult(double predicted, double actual, double[] oldWeights,
                            double[] newWeights, double error, double loss) {
            this.predicted = predicted;
            this.actual = actual;
            this.oldWeights = oldWeights.clone();
            this.newWeights = newWeights.clone();
            this.error = error;
            this.loss = loss;
        }

        public double getPredicted() {
            return predicted;
        }

        public double getActual() {
            return actual;
        }

        public double[] getOldWeights() {
            return oldWeights.clone();
        }

        public double[] getNewWeights() {
            return newWeights.clone();
        }

        public double getError() {
            return error;
        }

        public double getLoss() {
            return loss;
        }

        @Override
        public String toString() {
            return String.format("UpdateResult{predicted=%.4f, actual=%.1f, error=%.4f, loss=%.6f}",
                    predicted, actual, error, loss);
        }
    }
}
