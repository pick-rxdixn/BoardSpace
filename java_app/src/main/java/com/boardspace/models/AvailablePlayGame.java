
package com.boardspace.models;

public record AvailablePlayGame(

        int id,

        String title,

        String category

) {

    @Override
    public String toString() {

        return title + " (" + category + ")";
    }
}
