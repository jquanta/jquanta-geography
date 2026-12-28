package jquanta.geography.elections;

/// The six large families of ways to choose a parliament. In every family, countries have their own rules.
///
/// For the details, there is the library of JQuanta Maths, with the calculations behind each of them.
public enum ElectoralSystem {

    /// In every district, the candidate with the most votes wins, also without a majority. The United Kingdom, India, Canada and
    /// the United States do this. In some countries, a district has more than one seat.
    PLURALITY("The most votes win"),
    /// If nobody has a majority in a district, there is a second round. France does this.
    TWO_ROUNDS("Two rounds"),
    /// The voters put the candidates in order. In Australia, a district has one seat, and in Ireland and Malta a few.
    RANKED("Voters make an order"),
    /// The voters choose a party, and a party with 20% of the votes gets about 20% of the seats. The Netherlands, Brazil and South
    /// Africa do this.
    LIST("Lists of parties"),
    /// Some seats are for districts, and the others for lists. In Germany and New Zealand, the lists repair what the districts did
    /// wrong. In Japan and Taiwan, they are just added.
    MIXED("Districts and lists"),
    /// A district has a few seats, but every voter has only one vote. Vanuatu does this, and Japan did until 1993.
    ONE_VOTE("One vote for a few seats");

    private final String description;

    ElectoralSystem(String description) {
        this.description = description;
    }

    /// In a few words, such as "Two rounds".
    public String description() {
        return description;
    }
}
