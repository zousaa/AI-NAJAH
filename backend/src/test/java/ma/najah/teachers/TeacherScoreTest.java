package ma.najah.teachers;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TeacherScoreTest {

    @Test
    void newTeacherStartsNearPlatformMean() {
        // Un seul avis à 5 ne doit pas propulser la note : lissage vers la moyenne 4,2.
        double score = TeacherScore.compute(5.0, 1, 4.2, 0.8, 0.8, 0.8);
        // avis lissés = (10*4.2 + 5)/11 = 4.27 ; 0.4*4.27 + 0.3*4 + 0.2*4 + 0.1*4 = 4.1
        assertThat(score).isEqualTo(4.1);
    }

    @Test
    void manyGoodRatingsAndProgressionGiveExpertLevel() {
        double score = TeacherScore.compute(4.9, 214, 4.2, 0.95, 0.92, 0.95);
        assertThat(score).isGreaterThanOrEqualTo(4.6);
        assertThat(TeacherTier.EXPERT.isEligible(score, 214)).isTrue();
    }

    @Test
    void proRequiresTwentyRatedStudents() {
        assertThat(TeacherTier.PRO.isEligible(4.5, 19)).isFalse();
        assertThat(TeacherTier.PRO.isEligible(4.5, 20)).isTrue();
    }
}
