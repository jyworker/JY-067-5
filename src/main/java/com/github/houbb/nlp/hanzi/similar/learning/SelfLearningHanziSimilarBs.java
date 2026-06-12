package com.github.houbb.nlp.hanzi.similar.learning;

import com.github.houbb.heaven.support.instance.impl.Instances;
import com.github.houbb.heaven.util.common.ArgUtil;
import com.github.houbb.nlp.hanzi.similar.api.IHanziData;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilar;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarListData;
import com.github.houbb.nlp.hanzi.similar.core.HanziSimilar;
import com.github.houbb.nlp.hanzi.similar.core.HanziSimilarListDatas;
import com.github.houbb.nlp.hanzi.similar.support.data.HanziSimilarDatas;
import com.github.houbb.nlp.hanzi.similar.support.similar.HanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.support.similar.HanziSimilars;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SelfLearningHanziSimilarBs {

    private static final double DEFAULT_THRESHOLD = 0.5;

    private WeightConfig weightConfig;
    private WeightUpdater weightUpdater;
    private final EnhancedSimilarCore enhancedCore = new EnhancedSimilarCore();
    private String configPath;

    private IHanziData<Integer> bihuashuData = HanziSimilarDatas.bihuashu();
    private IHanziSimilar bihuashuSimilar = HanziSimilars.bihuashu();
    private IHanziData<String> jiegouData = HanziSimilarDatas.jiegou();
    private IHanziSimilar jiegouSimilar = HanziSimilars.jiegou();
    private IHanziData<String> bushouData = HanziSimilarDatas.bushou();
    private IHanziSimilar bushouSimilar = HanziSimilars.bushou();
    private IHanziData<String> sijiaoData = HanziSimilarDatas.sijiao();
    private IHanziSimilar sijiaoSimilar = HanziSimilars.sijiao();
    private IHanziSimilar pinyinSimilar = HanziSimilars.pinyin();
    private IHanziSimilar chaiziSimilar = HanziSimilars.chaizi();
    private IHanziSimilar hanziSimilar = Instances.singleton(HanziSimilar.class);
    private IHanziData<Double> userDefineData = HanziSimilarDatas.userDefine();
    private IHanziSimilarListData hanziSimilarListData = HanziSimilarListDatas.defaults();

    private IHanziSimilarContext context;
    private boolean autoSave = true;
    private double classificationThreshold = DEFAULT_THRESHOLD;

    private SelfLearningHanziSimilarBs() {
    }

    public static SelfLearningHanziSimilarBs newInstance() {
        return new SelfLearningHanziSimilarBs();
    }

    public SelfLearningHanziSimilarBs configPath(String configPath) {
        ArgUtil.notNull(configPath, "configPath");
        this.configPath = configPath;
        return this;
    }

    public SelfLearningHanziSimilarBs learningRate(double learningRate) {
        ArgUtil.notNegative(learningRate, "learningRate");
        if (this.weightUpdater == null || this.weightUpdater.getLearningRate() != learningRate
                || this.weightUpdater.getMinWeight() != WeightUpdater.DEFAULT_MIN_WEIGHT) {
            this.weightUpdater = new WeightUpdater(learningRate, WeightUpdater.DEFAULT_MIN_WEIGHT);
        }
        return this;
    }

    public SelfLearningHanziSimilarBs minWeight(double minWeight) {
        ArgUtil.notNegative(minWeight, "minWeight");
        double lr = this.weightUpdater != null ? this.weightUpdater.getLearningRate() : WeightUpdater.DEFAULT_LEARNING_RATE;
        this.weightUpdater = new WeightUpdater(lr, minWeight);
        return this;
    }

    public SelfLearningHanziSimilarBs autoSave(boolean autoSave) {
        this.autoSave = autoSave;
        return this;
    }

    public SelfLearningHanziSimilarBs classificationThreshold(double threshold) {
        ArgUtil.notNegative(threshold, "classificationThreshold");
        this.classificationThreshold = threshold;
        return this;
    }

    public SelfLearningHanziSimilarBs weightConfig(WeightConfig config) {
        ArgUtil.notNull(config, "weightConfig");
        this.weightConfig = config;
        return this;
    }

    public SelfLearningHanziSimilarBs init() {
        if (this.weightConfig == null) {
            if (this.configPath != null) {
                this.weightConfig = WeightConfig.load(this.configPath);
            } else {
                this.weightConfig = WeightConfig.load();
            }
        }
        if (this.weightUpdater == null) {
            this.weightUpdater = new WeightUpdater();
        }
        this.context = buildContext();
        return this;
    }

    private IHanziSimilarContext buildContext() {
        HanziSimilarContext ctx = new HanziSimilarContext();
        ctx.userDefineData(userDefineData)
                .bihuashuData(bihuashuData)
                .bihuashuSimilar(bihuashuSimilar)
                .bihuashuRate(weightConfig.getBihuashuRate())
                .jiegouData(jiegouData)
                .jiegouRate(weightConfig.getJiegouRate())
                .jiegouSimilar(jiegouSimilar)
                .bushouData(bushouData)
                .bushouSimilar(bushouSimilar)
                .bushouRate(weightConfig.getBushouRate())
                .sijiaoData(sijiaoData)
                .sijiaoRate(weightConfig.getSijiaoRate())
                .sijiaoSimilar(sijiaoSimilar)
                .pinyinRate(weightConfig.getPinyinRate())
                .pinyinSimilar(pinyinSimilar)
                .chaiziRate(weightConfig.getChaiziRate())
                .chaiziSimiar(chaiziSimilar);
        return ctx;
    }

    private void refreshContextWeights() {
        if (context instanceof HanziSimilarContext) {
            HanziSimilarContext ctx = (HanziSimilarContext) context;
            ctx.bihuashuRate(weightConfig.getBihuashuRate())
                    .jiegouRate(weightConfig.getJiegouRate())
                    .bushouRate(weightConfig.getBushouRate())
                    .sijiaoRate(weightConfig.getSijiaoRate())
                    .pinyinRate(weightConfig.getPinyinRate())
                    .chaiziRate(weightConfig.getChaiziRate());
        }
    }

    public double similar(char charOne, char charTwo) {
        String strOne = String.valueOf(charOne);
        String strTwo = String.valueOf(charTwo);

        if (strOne.equals(strTwo)) {
            return 1.0;
        }

        java.util.Map<String, Double> defineMap = context.userDefineData().dataMap();
        String defineKey = strOne + strTwo;
        if (defineMap.containsKey(defineKey)) {
            return defineMap.get(defineKey);
        }

        DimensionScores scores = enhancedCore.computeDimensionScores(context, strOne, strTwo);
        return scores.computeWeightedSimilarity(weightConfig);
    }

    public DimensionScores getDimensionScores(char charOne, char charTwo) {
        return enhancedCore.computeDimensionScores(context, String.valueOf(charOne), String.valueOf(charTwo));
    }

    public boolean isSimilar(char charOne, char charTwo) {
        return similar(charOne, charTwo) >= classificationThreshold;
    }

    public WeightUpdater.UpdateResult feedback(char charOne, char charTwo, boolean isSimilar) {
        String strOne = String.valueOf(charOne);
        String strTwo = String.valueOf(charTwo);

        if (strOne.equals(strTwo)) {
            return null;
        }

        DimensionScores scores = enhancedCore.computeDimensionScores(context, strOne, strTwo);
        WeightUpdater.UpdateResult result = weightUpdater.updateWeights(weightConfig, scores, isSimilar);

        refreshContextWeights();

        if (autoSave) {
            saveWeights();
        }

        return result;
    }

    public WeightUpdater.UpdateResult feedback(char charOne, char charTwo, double similarityLabel) {
        if (similarityLabel < 0 || similarityLabel > 1) {
            throw new IllegalArgumentException("similarityLabel must be between 0 and 1");
        }
        String strOne = String.valueOf(charOne);
        String strTwo = String.valueOf(charTwo);

        if (strOne.equals(strTwo)) {
            return null;
        }

        DimensionScores scores = enhancedCore.computeDimensionScores(context, strOne, strTwo);
        WeightUpdater.UpdateResult result = weightUpdater.updateWeights(weightConfig, scores, similarityLabel);

        refreshContextWeights();

        if (autoSave) {
            saveWeights();
        }

        return result;
    }

    public void saveWeights() {
        if (configPath != null) {
            weightConfig.save(configPath);
        } else {
            weightConfig.save();
        }
    }

    public void loadWeights() {
        if (configPath != null) {
            this.weightConfig = WeightConfig.load(configPath);
        } else {
            this.weightConfig = WeightConfig.load();
        }
        refreshContextWeights();
    }

    public void resetWeights() {
        this.weightConfig = new WeightConfig();
        refreshContextWeights();
        if (autoSave) {
            saveWeights();
        }
    }

    public List<String> similarList(char word, int limit) {
        ArgUtil.notNegative(limit, "limit");

        String wordStr = String.valueOf(word);
        List<String> mapList = hanziSimilarListData.similarList(wordStr);
        if (mapList == null || mapList.isEmpty()) {
            return Collections.emptyList();
        }

        int size = Math.min(limit, mapList.size());
        List<String> resultList = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            resultList.add(mapList.get(i));
        }
        return resultList;
    }

    public List<String> similarList(char word) {
        return similarList(word, 10);
    }

    public WeightConfig getWeightConfig() {
        return weightConfig;
    }

    public double getClassificationThreshold() {
        return classificationThreshold;
    }

    public boolean isAutoSave() {
        return autoSave;
    }

    public int getFeedbackCount() {
        return weightConfig != null ? weightConfig.getFeedbackCount() : 0;
    }
}
