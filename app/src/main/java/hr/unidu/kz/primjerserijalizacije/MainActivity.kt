package hr.unidu.kz.primjerserijalizacije
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import hr.unidu.kz.primjerserijalizacije.databinding.ActivityMainBinding
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class Adresa(val ulica: String = "", val grad: String = "")

@Serializable
data class Kupac(
    val id: Int = 0,
    val ime: String = "",
    @SerialName("e-mail") val eMail: String = "",
    val adresa: Adresa
)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var trenutniIndeks = 0
    private var listaKupaca = mutableListOf<Kupac>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSpremi.setOnClickListener { spremiNovog() }
        binding.btnUcitaj.setOnClickListener { ucitajPrvi() }
        binding.btnPrethodni.setOnClickListener { navigiraj(-1) }
        binding.btnSljedeci.setOnClickListener { navigiraj(1) }
        binding.btnObrisi.setOnClickListener { obrisiTrenutnog() }
    }

    private fun spremiNovog() {
        val noviId = binding.etId.text.toString().toIntOrNull() ?: 0
        // 1. Kreiraj objekt s ekrana
        val noviKupac = Kupac(
            id = noviId,
            ime = binding.etIme.text.toString(),
            eMail = binding.etEmail.text.toString(),
            adresa = Adresa(binding.etUlica.text.toString(), binding.etGrad.text.toString())
        )

        // 2. Učitaj trenutnu listu iz XML-a
        listaKupaca = ucitajSveIzSpremista().toMutableList()

        // 3. Potraži postoji li već kupac s tim ID-jem
        val postojeciIndeks = listaKupaca.indexOfFirst { it.id == noviId }

        if (postojeciIndeks != -1) {
            // Ako postoji, ažuriraj
            listaKupaca[postojeciIndeks] = noviKupac
            Toast.makeText(this, "Ažuriran kupac s ID-jem $noviId", Toast.LENGTH_SHORT).show()
        } else {
            // Ako ne postoji, dodaj na kraj liste
            listaKupaca.add(noviKupac)
            trenutniIndeks = listaKupaca.size - 1 // Pomakni pokazivač na zadnjeg dodanog
            Toast.makeText(this, "Spremljen novi kupac", Toast.LENGTH_SHORT).show()
        }

        // 4. Spremi cijelu listu natrag u SharedPreferences (XML)
        spremiListu()

        // 5. Osvježi brojač na ekranu
        prikaziKupca(noviKupac)
    }

    private fun spremiListu() {
        val sp = getSharedPreferences("moje_spremiste", Context.MODE_PRIVATE)
        val jsonString = Json.encodeToString(listaKupaca)
        sp.edit().putString("lista_kupaca", jsonString).apply()
    }

    private fun ucitajPrvi() {
        listaKupaca = ucitajSveIzSpremista().toMutableList()
        if (listaKupaca.isNotEmpty()) {
            trenutniIndeks = 0
            prikaziKupca(listaKupaca[0])
        } else {
            Toast.makeText(this, "Spremište je prazno", Toast.LENGTH_SHORT).show()
        }
    }

    private fun obrisiTrenutnog() {
        if (listaKupaca.isNotEmpty()) {
            // 1. Ukloni element s trenutne pozicije
            listaKupaca.removeAt(trenutniIndeks)

            // 2. Spremi ažuriranu listu natrag u XML spremište
            val sp = getSharedPreferences("moje_spremiste", Context.MODE_PRIVATE)
            val jsonString = Json.encodeToString(listaKupaca)
            sp.edit().putString("lista_kupaca", jsonString).apply()

            Toast.makeText(this, "Kupac obrisan", Toast.LENGTH_SHORT).show()

            if (listaKupaca.isEmpty()) {
                ocistiEkran()
            } else {
                if (trenutniIndeks >= listaKupaca.size) {
                    trenutniIndeks = listaKupaca.size - 1
                }
                prikaziKupca(listaKupaca[trenutniIndeks])
            }
        } else {
            Toast.makeText(this, "Kupac ne postoiji", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigiraj(smjer: Int) {
        val novaPozicija = trenutniIndeks + smjer
        if (novaPozicija in listaKupaca.indices) {
            trenutniIndeks = novaPozicija
            prikaziKupca(listaKupaca[trenutniIndeks])
        }
    }

    private fun ucitajSveIzSpremista(): List<Kupac> {
        val sp = getSharedPreferences("moje_spremiste", Context.MODE_PRIVATE)
        val jsonString = sp.getString("lista_kupaca", null)
        return if (jsonString != null) {
            Json.decodeFromString<List<Kupac>>(jsonString)
        } else {
            emptyList()
        }
    }

    private fun prikaziKupca(k: Kupac) {
        binding.etId.setText(k.id.toString())
        binding.etIme.setText(k.ime)
        binding.etEmail.setText(k.eMail)
        binding.etUlica.setText(k.adresa.ulica)
        binding.etGrad.setText(k.adresa.grad)

        val ukupno = listaKupaca.size
        val trenutni = if (ukupno > 0) trenutniIndeks + 1 else 0

        binding.tvBrojac.text = "Zapis $trenutni od $ukupno"
    }


    private fun ocistiEkran() {
        binding.etId.text.clear()
        binding.etIme.text.clear()
        binding.etEmail.text.clear()
        binding.etUlica.text.clear()
        binding.etGrad.text.clear()
        trenutniIndeks = 0
    }
}