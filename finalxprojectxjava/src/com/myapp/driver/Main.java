package com.myapp.driver;

import com.myapp.model.ChessCompetitor;
import com.myapp.model.SkatingCompetitor;

public class Main {
    public static void main(String[] args) {
       
        SkatingCompetitor skatingCompetitor = new SkatingCompetitor(1, "Isha", "Bhatta", "Beginner", 18, "UK");
        ChessCompetitor chessCompetitor = new ChessCompetitor(2, "Bandana", "Yadav", "Intermediate", 19, "Denmark");
      
        System.out.println(skatingCompetitor.getFullDetails());
        System.out.println(skatingCompetitor.getShortDetails());
        
        System.out.println("\n");
        
        System.out.println(chessCompetitor.getFullDetails());
        System.out.println(chessCompetitor.getShortDetails());
        
    }
}
