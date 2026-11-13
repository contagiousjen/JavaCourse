package Model.Helper;

import Model.University;

import java.util.Random;

public class RandomUniversityFactory {
    private final UniversityDataHelper helper;

    public RandomUniversityFactory(Random random) {
        this.helper = new UniversityDataHelper(random);
    }

    public University next() {
        return new University(helper.createMinimal());
    }
}
