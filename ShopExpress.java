package partie6;



public class ShopExpress {

 
    public static double effectuerPaiement(double montant, double solde) {
        // Erreur de saisie : montant invalide
        if (montant <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit être strictement positif. Valeur reçue : " + montant);
        }
        // Erreur métier : solde insuffisant
        if (montant > solde) {
            throw new ArithmeticException(
                "Solde insuffisant : solde=" + solde + ", montant demandé=" + montant);
        }
        return solde - montant;
    }


    public static double lireMontantLocal(String valeur) {
        double montant = 0.0;
        try {
            // Exception AUTOMATIQUE si la chaîne n'est pas un nombre valide
            montant = Double.parseDouble(valeur);

            // Exception MANUELLE si la valeur est négative
            if (montant < 0) {
                throw new IllegalArgumentException(
                    "Un montant ne peut pas être négatif : " + montant);
            }

        } catch (NumberFormatException e) {
            // Générée automatiquement par Double.parseDouble()
            System.out.println("  [Erreur format] Valeur non numérique : \"" + valeur + "\"");
            System.out.println("  → Valeur par défaut appliquée : 0.0");
            montant = 0.0;

        } catch (IllegalArgumentException e) {
            // Levée manuellement par notre code
            System.out.println("  [Erreur métier] " + e.getMessage());
            System.out.println("  → Valeur par défaut appliquée : 0.0");
            montant = 0.0;
        }
        return montant;
    }


    public static double lireMontantPropagé(String valeur)
            throws NumberFormatException, IllegalArgumentException {

        // Plus de try/catch : les exceptions remontent vers l'appelant
        double montant = Double.parseDouble(valeur);   // peut lever NumberFormatException

        if (montant < 0) {
            throw new IllegalArgumentException(
                "Montant négatif non autorisé : " + montant);  // levée manuelle
        }
        return montant;
    }


 
    public static double lireTransaction(double[] tab, int index) {
        return tab[index];   // peut lever ArrayIndexOutOfBoundsException ou NullPointerException
    }


    public static void main(String[] args) {

        separateur("PARTIE 1 – Gestion des erreurs de paiement");

        // ── Cas 1 : paiement valide ───────────────────────────────────────────
        System.out.println("» Cas 1 : paiement valide (montant=50, solde=200)");
        try {
            double nouveauSolde = effectuerPaiement(50, 200);
            System.out.println("  Paiement accepté. Nouveau solde : " + nouveauSolde);
        } catch (IllegalArgumentException e) {
            System.out.println("  [Erreur saisie] " + e.getMessage());
        } catch (ArithmeticException e) {
            System.out.println("  [Erreur métier] " + e.getMessage());
        } finally {
            // Le bloc finally s'exécute TOUJOURS : qu'il y ait une exception ou non.
            // Utile pour libérer des ressources, journaliser, fermer des connexions, etc.
            System.out.println("  → Fin de la transaction\n");
        }

        // ── Cas 2 : montant invalide (erreur technique / saisie) ──────────────
        System.out.println("» Cas 2 : montant invalide (montant=-10, solde=200)");
        try {
            effectuerPaiement(-10, 200);
        } catch (IllegalArgumentException e) {
            System.out.println("  [Erreur saisie] " + e.getMessage());
        } catch (ArithmeticException e) {
            System.out.println("  [Erreur métier] " + e.getMessage());
        } finally {
            System.out.println("  → Fin de la transaction\n");
        }

        // ── Cas 3 : solde insuffisant (erreur métier) ─────────────────────────
        System.out.println("» Cas 3 : solde insuffisant (montant=300, solde=100)");
        try {
            effectuerPaiement(300, 100);
        } catch (IllegalArgumentException e) {
            System.out.println("  [Erreur saisie] " + e.getMessage());
        } catch (ArithmeticException e) {
            System.out.println("  [Erreur métier / solde insuffisant] " + e.getMessage());
        } finally {
            System.out.println("  → Fin de la transaction\n");
        }

     
        separateur("PARTIE 2 – Gestion locale des exceptions");

        System.out.println("» lireMontantLocal(\"85.5\") :");
        double m1 = lireMontantLocal("85.5");
        System.out.println("  Résultat : " + m1);

        System.out.println("\n» lireMontantLocal(\"abc\") :");
        double m2 = lireMontantLocal("abc");
        System.out.println("  Résultat : " + m2);

        System.out.println("\n» lireMontantLocal(\"-20\") :");
        double m3 = lireMontantLocal("-20");
        System.out.println("  Résultat : " + m3);

     
        separateur("PARTIE 3 – Propagation des exceptions");

        // ── Cas 1 : propagation, valeur correcte ──────────────────────────────
        System.out.println("» lireMontantPropagé(\"120.0\") :");
        try {
            double mp1 = lireMontantPropagé("120.0");
            System.out.println("  Montant lu avec succès : " + mp1);
        } catch (NumberFormatException e) {
            System.out.println("  [Format invalide] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [Montant négatif] " + e.getMessage());
        }

        // ── Cas 2 : propagation, format invalide ──────────────────────────────
        System.out.println("\n» lireMontantPropagé(\"xyz\") :");
        try {
            lireMontantPropagé("xyz");
        } catch (NumberFormatException e) {
            System.out.println("  [Format invalide capturé dans main] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [Montant négatif] " + e.getMessage());
        }

        // ── Cas 3 : propagation, valeur négative ──────────────────────────────
        System.out.println("\n» lireMontantPropagé(\"-5\") :");
        try {
            lireMontantPropagé("-5");
        } catch (NumberFormatException e) {
            System.out.println("  [Format invalide] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  [Montant négatif capturé dans main] " + e.getMessage());
        }

 
        separateur("PARTIE 4 – Accès à un tableau de transactions");

        double[] transactions = {150.0, 89.5, 230.0, 45.0};

        // ── Cas 1 : accès valide ──────────────────────────────────────────────
        System.out.println("» lireTransaction(transactions, 2) :");
        try {
            double val = lireTransaction(transactions, 2);
            System.out.println("  Transaction[2] = " + val);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("  [Indice invalide] " + e.getMessage());
        } catch (NullPointerException e) {
            System.out.println("  [Tableau non initialisé] " + e.getMessage());
        }

        // ── Cas 2 : indice hors limites ───────────────────────────────────────
        System.out.println("\n» lireTransaction(transactions, 10) :");
        try {
            lireTransaction(transactions, 10);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("  [Indice invalide] Index 10 hors limites pour un tableau de taille "
                    + transactions.length);
        } catch (NullPointerException e) {
            System.out.println("  [Tableau non initialisé] " + e.getMessage());
        }

        // ── Cas 3 : tableau null ──────────────────────────────────────────────
        System.out.println("\n» lireTransaction(null, 0) :");
        try {
            lireTransaction(null, 0);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("  [Indice invalide] " + e.getMessage());
        } catch (NullPointerException e) {
            System.out.println("  [Tableau non initialisé] Le tableau passé en paramètre est null.");
        }

      

        separateur("FIN DU TP 7");
    }

    // ── Utilitaire d'affichage ─────────────────────────────────────────────────
    private static void separateur(String titre) {
       
        System.out.printf( "║  %-52s║%n", titre);
      
    }
}