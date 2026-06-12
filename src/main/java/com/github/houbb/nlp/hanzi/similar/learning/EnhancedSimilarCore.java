package com.github.houbb.nlp.hanzi.similar.learning;

import com.github.houbb.heaven.util.util.ArrayPrimitiveUtil;
import com.github.houbb.nlp.hanzi.similar.api.IHanziData;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.util.ChaiziHelper;
import com.github.houbb.pinyin.util.PinyinHelper;

import java.util.List;
import java.util.Map;

public class EnhancedSimilarCore {

    public DimensionScores computeDimensionScores(IHanziSimilarContext context, String charOne, String charTwo) {
        double jiegouScore = computeJiegouScore(context, charOne, charTwo);
        double sijiaoScore = computeSijiaoScore(context, charOne, charTwo);
        double chaiziScore = computeChaiziScore(context, charOne, charTwo);
        double bushouScore = computeBushouScore(context, charOne, charTwo);
        double bihuashuScore = computeBihuashuScore(context, charOne, charTwo);
        double pinyinScore = computePinyinScore(charOne, charTwo);

        return new DimensionScores(jiegouScore, sijiaoScore, chaiziScore,
                bushouScore, bihuashuScore, pinyinScore);
    }

    private double computeJiegouScore(IHanziSimilarContext context, String charOne, String charTwo) {
        IHanziData<String> jiegouData = context.jiegouData();
        if (jiegouData == null) return 0;

        Map<String, String> map = jiegouData.dataMap();
        String jiegouOne = map.get(charOne);
        String jiegouTwo = map.get(charTwo);

        if (jiegouOne != null && jiegouTwo != null && jiegouOne.equals(jiegouTwo)) {
            return 1.0;
        }
        return 0;
    }

    private double computeSijiaoScore(IHanziSimilarContext context, String charOne, String charTwo) {
        IHanziData<String> sijiaoData = context.sijiaoData();
        if (sijiaoData == null) return 0;

        Map<String, String> map = sijiaoData.dataMap();
        String codeOne = map.get(charOne);
        String codeTwo = map.get(charTwo);

        if (codeOne != null && codeTwo != null && codeOne.length() == codeTwo.length()) {
            int len = codeOne.length();
            if (len <= 0) return 0;

            int total = 0;
            for (int i = 0; i < len; i++) {
                if (codeOne.charAt(i) == codeTwo.charAt(i)) {
                    total++;
                }
            }
            return (double) total / len;
        }
        return 0;
    }

    private double computeBushouScore(IHanziSimilarContext context, String charOne, String charTwo) {
        IHanziData<String> bushouData = context.bushouData();
        if (bushouData == null) return 0;

        Map<String, String> map = bushouData.dataMap();
        String bushouOne = map.get(charOne);
        String bushouTwo = map.get(charTwo);

        if (bushouOne != null && bushouTwo != null && bushouOne.equals(bushouTwo)) {
            return 1.0;
        }
        return 0;
    }

    private double computeBihuashuScore(IHanziSimilarContext context, String charOne, String charTwo) {
        IHanziData<Integer> bihuashuData = context.bihuashuData();
        if (bihuashuData == null) return 0;

        Map<String, Integer> map = bihuashuData.dataMap();
        Integer numberOne = map.get(charOne);
        Integer numberTwo = map.get(charTwo);

        if (numberOne != null && numberTwo != null) {
            int max = Math.max(numberOne, numberTwo);
            if (max == 0) return 0;
            return 1.0 - Math.abs((numberOne - numberTwo) * 1.0 / max);
        }
        return 0;
    }

    private double computePinyinScore(String charOne, String charTwo) {
        try {
            String pinyinOne = PinyinHelper.toPinyin(charOne);
            String pinyinTwo = PinyinHelper.toPinyin(charTwo);
            if (pinyinOne != null && pinyinOne.equals(pinyinTwo)) {
                return 1.0;
            }
        } catch (Exception e) {
            // ignore
        }
        return 0;
    }

    private double computeChaiziScore(IHanziSimilarContext context, String charOne, String charTwo) {
        try {
            int numberOne = getChaiziNumber(charOne, context);
            int numberTwo = getChaiziNumber(charTwo, context);

            char[] charsOne = getSplitChars(charOne);
            char[] charsTwo = getSplitChars(charTwo);

            int minLen = Math.min(charsOne.length, charsTwo.length);

            double totalScore = 0.0;
            for (int i = 0; i < minLen; i++) {
                char iChar = charsOne[i];
                String textChar = String.valueOf(iChar);
                if (ArrayPrimitiveUtil.contains(charsTwo, iChar)) {
                    int textNumber = getChaiziNumber(textChar, context);

                    double scoreOne = (double) textNumber / numberOne;
                    double scoreTwo = (double) textNumber / numberTwo;

                    totalScore += (scoreOne + scoreTwo) / 2.0;
                }
            }

            return totalScore;
        } catch (Exception e) {
            return 0;
        }
    }

    private char[] getSplitChars(String charWord) {
        List<String> stringList = ChaiziHelper.chai(charWord.charAt(0));
        String string = stringList.get(0);
        return string.toCharArray();
    }

    private int getChaiziNumber(String text, IHanziSimilarContext context) {
        IHanziData<Integer> bihuashuData = context.bihuashuData();
        if (bihuashuData == null) return 1;

        Map<String, Integer> map = bihuashuData.dataMap();
        Integer number = map.get(text);
        return number != null ? number : 1;
    }
}
