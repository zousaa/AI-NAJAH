package ma.najah.teachers;

/**
 * Paliers de l'abonnement Professeur.
 */
public enum TeacherTier {

    DECOUVERTE(0, 1, 10, 0.25, 0.0, 0),
    PRO(199, 3, 25, 0.15, 4.2, 20),
    EXPERT(399, Integer.MAX_VALUE, 40, 0.10, 4.6, 20);

    private final int monthlyPriceMad;
    private final int maxVirtualClasses;
    private final int baseSeatsPerClass;
    private final double commissionRate;
    private final double minScore;
    private final int minRatedStudents;

    TeacherTier(int monthlyPriceMad, int maxVirtualClasses, int baseSeatsPerClass,
                double commissionRate, double minScore, int minRatedStudents) {
        this.monthlyPriceMad = monthlyPriceMad;
        this.maxVirtualClasses = maxVirtualClasses;
        this.baseSeatsPerClass = baseSeatsPerClass;
        this.commissionRate = commissionRate;
        this.minScore = minScore;
        this.minRatedStudents = minRatedStudents;
    }

    public int monthlyPriceMad() {
        return monthlyPriceMad;
    }

    public int maxVirtualClasses() {
        return maxVirtualClasses;
    }

    public int baseSeatsPerClass() {
        return baseSeatsPerClass;
    }

    public double commissionRate() {
        return commissionRate;
    }

    /**
     * Un professeur peut souscrire ce palier si sa note et son nombre d'élèves notants le permettent.
     * Le palier Expert exige en plus une progression mesurée positive, vérifiée par l'appelant.
     */
    public boolean isEligible(double score, int ratedStudents) {
        return score >= minScore && ratedStudents >= minRatedStudents;
    }
}
