package com.cemil.sanalbot;

import java.util.List;

/** Indicators over chronological, closed candles. */
public final class MarketEngine {
    private MarketEngine() {}

    public static double ema(List<Double> values, int period) {
        if (!validSeries(values, period)) return Double.NaN;
        double multiplier = 2.0 / (period + 1);
        double result = 0;
        for (int i = 0; i < period; i++) result += values.get(i) / period;
        for (int i = period; i < values.size(); i++) {
            result = values.get(i) * multiplier + result * (1 - multiplier);
        }
        return result;
    }

    public static double rsi(List<Double> prices, int period) {
        if (!validSeries(prices, period + 1)) return Double.NaN;
        double gains = 0, losses = 0;
        for (int i = 1; i <= period; i++) {
            double change = prices.get(i) - prices.get(i - 1);
            gains += Math.max(change, 0);
            losses += Math.max(-change, 0);
        }
        gains /= period;
        losses /= period;
        for (int i = period + 1; i < prices.size(); i++) {
            double change = prices.get(i) - prices.get(i - 1);
            gains = (gains * (period - 1) + Math.max(change, 0)) / period;
            losses = (losses * (period - 1) + Math.max(-change, 0)) / period;
        }
        if (losses == 0) return gains == 0 ? 50 : 100;
        return 100 - 100 / (1 + gains / losses);
    }

    public static String signal(List<Double> closes) {
        return signal(closes, 9, 21, 50, 67, 33, 50);
    }

    public static String signal(List<Double> closes, int fastEma, int slowEma,
            double longRsiMin, double longRsiMax, double shortRsiMin, double shortRsiMax) {
        if (fastEma <= 0 || slowEma <= fastEma || closes == null
                || closes.size() < Math.max(55, slowEma + 1)) return "BEKLE";
        double fast = ema(closes, fastEma);
        double slow = ema(closes, slowEma);
        double strength = rsi(closes, 14);
        if (!Double.isFinite(fast) || !Double.isFinite(slow) || !Double.isFinite(strength)) {
            return "BEKLE";
        }
        if (fast > slow && strength >= longRsiMin && strength <= longRsiMax) return "LONG";
        if (fast < slow && strength >= shortRsiMin && strength <= shortRsiMax) return "SHORT";
        return "BEKLE";
    }

    /** MACD(12,26,9) histogram. */
    public static double macdHist(List<Double> closes) {
        if (!validSeries(closes, 34)) return Double.NaN;
        double fast = seedEma(closes, 12);
        double slow = seedEma(closes, 26);
        double fastMultiplier = 2.0 / 13;
        double slowMultiplier = 2.0 / 27;
        double[] macd = new double[closes.size() - 25];
        int count = 0;
        for (int i = 12; i < closes.size(); i++) {
            fast = closes.get(i) * fastMultiplier + fast * (1 - fastMultiplier);
            if (i >= 26) slow = closes.get(i) * slowMultiplier + slow * (1 - slowMultiplier);
            if (i >= 25) macd[count++] = fast - slow;
        }
        double signal = 0;
        for (int i = 0; i < 9; i++) signal += macd[i] / 9;
        double signalMultiplier = 0.2;
        for (int i = 9; i < count; i++) {
            signal = macd[i] * signalMultiplier + signal * (1 - signalMultiplier);
        }
        return macd[count - 1] - signal;
    }

    /** Wilder's Average Directional Index, in the range 0-100. */
    public static double adx(List<Double> highs, List<Double> lows, List<Double> closes, int period) {
        if (!validOhlc(highs, lows, closes, period * 2)) return Double.NaN;
        double trueRange = 0, plusDm = 0, minusDm = 0;
        double[] dx = new double[closes.size() - period];
        int count = 0;
        for (int i = 1; i < closes.size(); i++) {
            double up = highs.get(i) - highs.get(i - 1);
            double down = lows.get(i - 1) - lows.get(i);
            double plus = up > down && up > 0 ? up : 0;
            double minus = down > up && down > 0 ? down : 0;
            double tr = Math.max(highs.get(i) - lows.get(i),
                    Math.max(Math.abs(highs.get(i) - closes.get(i - 1)),
                            Math.abs(lows.get(i) - closes.get(i - 1))));
            if (i <= period) {
                trueRange += tr;
                plusDm += plus;
                minusDm += minus;
            } else {
                trueRange = trueRange - trueRange / period + tr;
                plusDm = plusDm - plusDm / period + plus;
                minusDm = minusDm - minusDm / period + minus;
            }
            if (i >= period) {
                double directionalTotal = plusDm + minusDm;
                dx[count++] = directionalTotal == 0 ? 0
                        : 100 * Math.abs(plusDm - minusDm) / directionalTotal;
            }
        }
        double result = 0;
        for (int i = 0; i < period; i++) result += dx[i] / period;
        for (int i = period; i < count; i++) {
            result = (result * (period - 1) + dx[i]) / period;
        }
        return result;
    }

    /** Average true range as a percentage of the latest close. */
    public static double atrPct(List<Double> highs, List<Double> lows, List<Double> closes, int period) {
        if (period <= 0 || closes == null || closes.size() <= period
                || !validOhlc(highs, lows, closes, closes.size()) || closes.get(closes.size() - 1) <= 0) {
            return Double.NaN;
        }
        double sum = 0;
        for (int i = closes.size() - period; i < closes.size(); i++) {
            double previousClose = closes.get(i - 1);
            sum += Math.max(highs.get(i) - lows.get(i),
                    Math.max(Math.abs(highs.get(i) - previousClose), Math.abs(lows.get(i) - previousClose)));
        }
        return sum / period / closes.get(closes.size() - 1) * 100;
    }

    private static double seedEma(List<Double> values, int period) {
        double result = 0;
        for (int i = 0; i < period; i++) result += values.get(i) / period;
        return result;
    }

    private static boolean validSeries(List<Double> values, int minimumSize) {
        if (values == null || minimumSize <= 0 || values.size() < minimumSize) return false;
        for (Double value : values) {
            if (value == null || !Double.isFinite(value)) return false;
        }
        return true;
    }

    private static boolean validOhlc(List<Double> highs, List<Double> lows,
            List<Double> closes, int minimumSize) {
        if (!validSeries(highs, minimumSize) || !validSeries(lows, minimumSize)
                || !validSeries(closes, minimumSize)
                || highs.size() != lows.size() || highs.size() != closes.size()) return false;
        for (int i = 0; i < highs.size(); i++) {
            if (highs.get(i) < lows.get(i)) return false;
        }
        return true;
    }
}
