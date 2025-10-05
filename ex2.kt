package Dev

abstract class Vehicule(val immatriculation: String, val marque: String, val modele: String,
                        var kilometrage: Int, var disponible: Boolean = true) {
    open fun afficherDetails() {
        println("Immatriculation: $immatriculation, Marque: $marque, Modèle: $modele, " +
                "Km: $kilometrage, Disponible: $disponible")
    }

    fun estDisponible(): Boolean = disponible
    fun marquerIndisponible() { disponible = false }
    fun marquerDisponible() { disponible = true }
    fun mettreAJourKilometrage(km: Int) { kilometrage = km }
}
class Voiture(immatriculation: String, marque: String, modele: String, kilometrage: Int,
              var nombrePortes: Int, var typeCarburant: String)
    : Vehicule(immatriculation, marque, modele, kilometrage) {
    override fun afficherDetails() {
        println("Voiture - $marque $modele ($immatriculation), " +
                "Km: $kilometrage, Portes: $nombrePortes, Carburant: $typeCarburant, Disponible: $disponible")
    }
}
class Moto(immatriculation: String, marque: String, modele: String, kilometrage: Int,
           var cylindree: Int) : Vehicule(immatriculation, marque, modele, kilometrage) {
    override fun afficherDetails() {
        println("Moto - $marque $modele ($immatriculation), Km: $kilometrage, " +
                "Cylindrée: ${cylindree}cc, Disponible: $disponible")
    }
}
class Conducteur(val nom: String, val prenom: String, val numeroPermis: String) {
    fun afficherDetails() {
        println("Conducteur: $prenom $nom, Permis: $numeroPermis")
    }
}
class Reservation(val vehicule: Vehicule, val conducteur: Conducteur, val dateDebut: String,
                  val dateFin: String, val kilometrageDebut: Int, var kilometrageFin: Int? = null) {
    fun cloturerReservation(kilometrageRetour: Int) {
        kilometrageFin = kilometrageRetour
        vehicule.mettreAJourKilometrage(kilometrageRetour)
        vehicule.marquerDisponible()
    }

    fun afficherDetails() {
        println("Réservation: ${conducteur.prenom} ${conducteur.nom} a réservé ${vehicule.marque} ${vehicule.modele} " +
                "du $dateDebut au $dateFin, Km début: $kilometrageDebut, Km fin: ${kilometrageFin ?: "Non défini"}")
    }
}
class ParcAutomobile {
    val vehicules: MutableList<Vehicule> = mutableListOf()
    val reservations: MutableList<Reservation> = mutableListOf()

    fun ajouterVehicule(vehicule: Vehicule) {
        vehicules.add(vehicule)
    }

    fun supprimerVehicule(immatriculation: String) {
        vehicules.removeIf { it.immatriculation == immatriculation }
    }
    fun reserverVehicule(immatriculation: String, conducteur: Conducteur,
                         dateDebut: String, dateFin: String): Reservation {
        val vehicule = vehicules.find { it.immatriculation == immatriculation }
            ?: throw VehiculeNonTrouveException("Véhicule " +
                    "$immatriculation introuvable.")
        if (!vehicule.estDisponible()) {
            throw VehiculeIndisponibleException("Le véhicule " +
                    "$immatriculation n’est pas disponible.")
        }
        vehicule.marquerIndisponible()
        val reservation = Reservation(vehicule, conducteur, dateDebut,
            dateFin, vehicule.kilometrage)
        reservations.add(reservation)
        return reservation
    }

    fun afficherVehiculesDisponibles() {
        println("Véhicules disponibles :")
        vehicules.filter { it.estDisponible() }.forEach { it.afficherDetails() }
    }

    fun afficherReservations() {
        println("Réservations en cours :")
        reservations.forEach { it.afficherDetails() }
    }
}

class VehiculeIndisponibleException(message: String) : Exception(message)
class VehiculeNonTrouveException(message: String) : Exception(message)

fun main() {
    val parc = ParcAutomobile()

    val v1 = Voiture("A123", "Toyota", "Corolla",
        50000, 4, "Essence")
    val v2 = Voiture("B456", "Peugeot", "308",
        30000, 5, "Diesel")
    val m1 = Moto("M789", "Yamaha", "MT-07",
        12000, 689)

    parc.ajouterVehicule(v1)
    parc.ajouterVehicule(v2)
    parc.ajouterVehicule(m1)

    val c1 = Conducteur("Dupont", "Jean", "PERMIS123")
    val c2 = Conducteur("Ali", "Karim", "PERMIS456")

    val r1 = parc.reserverVehicule("A123", c1,
        "2025-10-05", "2025-10-10")
    val r2 = parc.reserverVehicule("M789", c2,
        "2025-10-06", "2025-10-08")

    parc.afficherVehiculesDisponibles()
    parc.afficherReservations()

    r1.cloturerReservation(50500)

    println("Après retour :")
    parc.afficherVehiculesDisponibles()
    parc.afficherReservations()
}