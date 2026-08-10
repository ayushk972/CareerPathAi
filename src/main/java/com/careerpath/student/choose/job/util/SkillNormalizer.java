package com.careerpath.student.choose.job.util;

public class SkillNormalizer {

    public static String getCanonicalSkill(String skill) {
        if (skill == null) return "";
        String normalized = skill.trim().toLowerCase()
            .replaceAll("\\s+", " ")
            .replaceAll("[^a-zA-Z0-9#+ ]", ""); // Keep # for C# and + for C++

        // OOP
        if (normalized.equals("oop") || normalized.equals("oops") || normalized.equals("oop principles") || 
            normalized.equals("object oriented programming") || normalized.equals("objectoriented programming") || 
            normalized.equals("object oriented programming principles")) {
            return "oop";
        }

        // Spring
        if (normalized.equals("spring") || normalized.equals("spring framework") || normalized.equals("spring boot") || 
            normalized.equals("spring mvc") || normalized.equals("spring data jpa") || normalized.equals("spring data")) {
            return "spring";
        }

        // SQL / Databases
        if (normalized.equals("sql") || normalized.equals("mysql") || normalized.equals("mysql database") || 
            normalized.equals("sqlite") || normalized.equals("postgresql") || normalized.equals("postgres")) {
            return "sql";
        }

        // C++
        if (normalized.equals("c plus plus") || normalized.equals("cpp") || normalized.equals("c++")) {
            return "c++";
        }

        // JavaScript
        if (normalized.equals("javascript") || normalized.equals("js") || normalized.equals("es6")) {
            return "javascript";
        }

        // React
        if (normalized.equals("react") || normalized.equals("reactjs") || normalized.equals("react js") || normalized.equals("nextjs") || normalized.equals("next js")) {
            return "react";
        }

        // Python
        if (normalized.equals("python") || normalized.equals("python programming") || normalized.equals("python3") || normalized.equals("python 3")) {
            return "python";
        }

        // HTML
        if (normalized.equals("html") || normalized.equals("html5")) {
            return "html";
        }

        // CSS
        if (normalized.equals("css") || normalized.equals("css3") || normalized.equals("sass") || normalized.equals("scss")) {
            return "css";
        }

        return normalized;
    }

    public static boolean areSkillsEquivalent(String s1, String s2) {
        if (s1 == null || s2 == null) return false;
        return getCanonicalSkill(s1).equals(getCanonicalSkill(s2));
    }
}
