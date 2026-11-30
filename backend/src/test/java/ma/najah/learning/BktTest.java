package ma.najah.learning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class BktTest {

    private final BktParams params = BktParams.DEFAULT;

    @Test
    void correctAnswerRaisesMastery() {
        assertThat(Bkt.update(0.20, true, params)).isGreaterThan(0.20);
    }

    @Test
    void wrongAnswerLowersMasteryBeforeLearning() {
        // posterior = 0.5*0.1 / (0.5*0.1 + 0.5*0.8) = 0.1111 ; + (1 - 0.1111)*0.15 = 0.2444
        assertThat(Bkt.update(0.50, false, params)).isCloseTo(0.2444, within(1e-3));
    }

    @Test
    void knownValueForCorrectAnswer() {
        // posterior = 0.2*0.9 / (0.2*0.9 + 0.8*0.2) = 0.5294 ; + (1 - 0.5294)*0.15 = 0.6
        assertThat(Bkt.update(0.20, true, params)).isCloseTo(0.60, within(1e-3));
    }

    @Test
    void repeatedSuccessLeadsToMastery() {
        double p = params.pInit();
        for (int i = 0; i < 6; i++) {
            p = Bkt.update(p, true, params);
        }
        assertThat(Bkt.isMastered(p)).isTrue();
    }

    @Test
    void rejectsInvalidParameters() {
        assertThatThrownBy(() -> new BktParams(0.2, 0.1, 0.6, 0.5))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
