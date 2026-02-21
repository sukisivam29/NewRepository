package com.hashira.assess;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.math.BigInteger;
import java.util.*;

public class Main {

    public static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File("C:\\Users\\VSB-AIDSPC79\\Downloads\\assess\\assess\\src\\main\\java\\com\\hashira\\assess\\data.txt"));

        int k = root.get("keys").get("k").asInt();

        List<Point> points = new ArrayList<>();

        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();

        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            if (entry.getKey().equals("keys")) continue;
            BigInteger x = new BigInteger(entry.getKey());
            int base = Integer.parseInt(entry.getValue().get("base").asText());
            String value = entry.getValue().get("value").asText();
            BigInteger y = new BigInteger(value, base);
            points.add(new Point(x, y));
        }
        points = points.subList(0, k);
        BigInteger secret = lagrange(points);
        System.out.println("Secret:"+secret);
    }

   public static BigInteger lagrange(List<Point> pts) {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < pts.size(); i++) {
            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;
            for (int j = 0; j < pts.size(); j++) {
                if (i != j) {
                    num = num.multiply(pts.get(j).x.negate());
                    den = den.multiply(pts.get(i).x.subtract(pts.get(j).x));
                }
            }
            BigInteger term = pts.get(i).y.multiply(num).divide(den);
            result = result.add(term);
        }
        return result;
    }
}
