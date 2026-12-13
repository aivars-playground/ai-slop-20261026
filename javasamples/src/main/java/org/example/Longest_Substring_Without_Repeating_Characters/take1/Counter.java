package org.example.Longest_Substring_Without_Repeating_Characters.take1;

public class Counter {

    public static int maxSubstringHeterogramLength(String input) {
        String heterogram = "";
        int maxLength = 0;
        for (int i = 0; i < input.length(); i++) {
            char currentChar =  input.charAt(i);
            int firstOccurance = heterogram.indexOf(currentChar);
            if (firstOccurance > -1) {
                heterogram = heterogram.substring(firstOccurance+1);
            }
            heterogram = heterogram + currentChar;
            int currentLengthOfSubstring = heterogram.length();
            if (currentLengthOfSubstring > maxLength) {maxLength = currentLengthOfSubstring;}
        }

        return maxLength;
    }
}
