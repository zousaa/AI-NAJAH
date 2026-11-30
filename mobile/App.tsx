import { Pressable, SafeAreaView, StyleSheet, Text, View } from "react-native";

const GREEN = "#0E7C66";

/**
 * Écran d'accueil élève (squelette). Maquette de référence : canevas « Najah AI Hub — Écrans exemplaires ».
 */
export default function App() {
  return (
    <SafeAreaView style={styles.screen}>
      <View style={styles.header}>
        <Text style={styles.hello}>Salam,</Text>
        <Text style={styles.name}>[Prénom]</Text>
      </View>

      <View style={styles.card}>
        <Text style={styles.cardLabel}>Plan Bac</Text>
        <Text style={styles.cardTitle}>Ton plan du jour arrive ici</Text>
        <Text style={styles.cardText}>Diagnostic, carte des lacunes et révisions espacées.</Text>
      </View>

      <Pressable accessibilityRole="button" style={styles.doubt}>
        <Text style={styles.doubtText}>J'ai un doute : prendre une photo</Text>
      </Pressable>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: "#F5F6F8", padding: 20, gap: 16 },
  header: { gap: 2 },
  hello: { fontSize: 13, color: "#5B6275" },
  name: { fontSize: 24, fontWeight: "700", color: "#12172B" },
  card: { backgroundColor: GREEN, borderRadius: 16, padding: 16, gap: 6 },
  cardLabel: { color: "#FFFFFF", opacity: 0.9, fontSize: 13 },
  cardTitle: { color: "#FFFFFF", fontSize: 18, fontWeight: "700" },
  cardText: { color: "#FFFFFF", fontSize: 13 },
  doubt: {
    minHeight: 52,
    borderRadius: 14,
    backgroundColor: "#12172B",
    alignItems: "center",
    justifyContent: "center",
  },
  doubtText: { color: "#FFFFFF", fontWeight: "600", fontSize: 15 },
});
