package ma.najah.classes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;
import ma.najah.teachers.TeacherTier;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class SeatPolicyTest {

    @Test
    void baseSeatsUntilTenRatings() {
        assertThat(SeatPolicy.seatLimit(TeacherTier.PRO, 4.9, 9)).isEqualTo(25);
    }

    @Test
    void highScoreGivesTwentyPercentMoreSeats() {
        assertThat(SeatPolicy.seatLimit(TeacherTier.PRO, 4.6, 30)).isEqualTo(30);
        assertThat(SeatPolicy.seatLimit(TeacherTier.EXPERT, 4.8, 200)).isEqualTo(48);
    }

    @Test
    void lowScoreReducesSeats() {
        assertThat(SeatPolicy.seatLimit(TeacherTier.DECOUVERTE, 3.6, 12)).isEqualTo(8);
    }

    @Test
    void classClosesAfterTwoMonthsBelowThreePointFive() {
        assertThat(SeatPolicy.acceptsNewEnrollments(3.4, 1)).isTrue();
        assertThat(SeatPolicy.acceptsNewEnrollments(3.4, 2)).isFalse();
    }

    @Test
    void teacherCannotChargeOwnRealClassStudent() {
        UUID teacher = UUID.randomUUID();
        Assertions.assertThatThrownBy(() -> ConflictOfInterestRule.check(teacher, Set.of(teacher)))
                .isInstanceOf(ConflictOfInterestException.class);
        ConflictOfInterestRule.check(teacher, Set.of(UUID.randomUUID()));
    }
}
