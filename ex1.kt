package Dev

open class Personne(val nom:String,val prenom:String,val email: String){
    fun afficherinfos(){
        println("Nom: $nom \n Prenom: $prenom \n Email: $email")
    }
}

class Livre(val titre: String,val auteur: String,val isbn: String,var nombreExemplaires:Int){
    fun afficherDetails(){
        println("Titre: $titre, Auteur: $auteur, ISBN: $isbn, Nombres: $nombreExemplaires")
    }
    fun disponiblePourEmprunt(): Boolean{
        return nombreExemplaires > 0
    }
    fun mettreAJourStock(nouveauStock:Int){
        nombreExemplaires = nouveauStock
    }
}

class Emprunt(val utilisateur: Utilisateur,val livre: Livre,val dateEmprunt: String,var dateRetour: String?=null){
    fun afficherDetails(){
        println("Emprunt - Utilisateur : ${utilisateur.prenom} ${utilisateur.nom}, " +
                "Livre : ${livre.titre}, Date emprunt : $dateEmprunt, " +
                "Date retour : ${dateRetour ?: "Pas encore retourné"}")
    }
    fun retournerLivre(dateRetour: String){
        this.dateRetour=dateRetour
        livre.mettreAJourStock(livre.nombreExemplaires+1)
    }
}

class Utilisateur(nom: String,prenom: String,email: String,val idUtilisateur: Int):Personne(nom,prenom,email){
    val emprunts: MutableList<Emprunt> = mutableListOf()
    fun emprunterLivre(livre:Livre,dateEmprunt: String){
        if (livre.disponiblePourEmprunt()){
            val emprunt = Emprunt(this,livre,dateEmprunt)
            emprunts.add(emprunt)
            livre.mettreAJourStock(livre.nombreExemplaires - 1)
            println("${prenom} a emprunté le livre : ${livre.titre}")

        }else{
            println("Le livre '${livre.titre}' n’est pas disponible")
        }
    }
    fun afficherEmprunts() {
        println("Emprunts de $prenom $nom :")
        if (emprunts.isEmpty()) {
            println("Aucun emprunt.")
        } else {
            emprunts.forEach { it.afficherDetails() }
        }
    }
}
abstract class GestionBibliotheque {
    val utilisateurs: MutableList<Utilisateur> = mutableListOf()
    val livres: MutableList<Livre> = mutableListOf()

    abstract fun ajouterUtilisateur(utilisateur: Utilisateur)
    abstract fun ajouterLivre(livre: Livre)
    abstract fun afficherTousLesLivres()
}
class Bibliotheque : GestionBibliotheque() {
    override fun ajouterUtilisateur(utilisateur: Utilisateur) {
        utilisateurs.add(utilisateur)
    }
    override fun ajouterLivre(livre: Livre) {
        livres.add(livre)
    }
    override fun afficherTousLesLivres() {
        println("Liste des livres :")
        livres.forEach { it.afficherDetails() }
    }
    fun rechercherLivreParTitre(titre: String): Livre? {
        for (livre in livres) {
            if (livre.titre == titre) {
                return livre
            }
        }
        return null
    }
}
fun main() {
    val biblio = Bibliotheque()
    val livre1 = Livre("Kotlin pour les débutants", "Martin Dupont", "ISBN001", 2)
    val livre2 = Livre("Programmation Android", "Sarah Benali", "ISBN002", 1)
    val user1 = Utilisateur("Dupont", "Jean", "jean@mail.com", 1)
    val user2 = Utilisateur("Ali", "Karim", "karim@mail.com", 2)

    biblio.ajouterLivre(livre1)
    biblio.ajouterLivre(livre2)
    biblio.ajouterUtilisateur(user1)
    biblio.ajouterUtilisateur(user2)

    biblio.afficherTousLesLivres()

    user1.emprunterLivre(livre1, "2025-10-04")
    user2.emprunterLivre(livre2, "2025-10-05")
    user2.emprunterLivre(livre1, "2025-10-05")

    user1.afficherEmprunts()
    user2.afficherEmprunts()

    val empruntARetourner = user1.emprunts[0]
    empruntARetourner.retournerLivre("2025-10-10")

    println("Après retour :")
    biblio.afficherTousLesLivres()
    user1.afficherEmprunts()
}