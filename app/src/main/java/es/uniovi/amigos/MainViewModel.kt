package es.uniovi.amigos

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _amigosList = MutableLiveData<List<Amigo>>()
    val amigosList: LiveData<List<Amigo>> = _amigosList

    var userName: String? = null
        private set
    var userId: Int? = null

    private val locationFlow = application.createLocationFlow()
    private var escuchandoGps = false

    init {
        Log.d("MainViewModel", "MainViewModel created")
    }

    fun getAmigosList() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getAmigos()
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Error al pedir amigos: ${response.code()}")
                    return@launch
                }
                val lista = response.body()
                if (lista == null) {
                    Log.e("MainViewModel", "La lista de amigos llegó vacía (null)")
                    return@launch
                }
                _amigosList.value = lista
                Log.d("MainViewModel", "Amigos: ${amigosList.value}")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción al pedir amigos", e)
            }
        }
    }

    fun setUserName(name: String) {
        userName = name
        Log.d("MainViewModel", "Nombre de usuario establecido: $userName")

        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getAmigoByName(name)
                val amigo = response.body()
                if (!response.isSuccessful || amigo == null) {
                    Log.e("MainViewModel", "No se encontró el usuario: ${response.code()}")
                    return@launch
                }
                userId = amigo.id

                val token = FirebaseMessaging.getInstance().token.await()
                Log.d("MainViewModel", "Usuario: $userName, Id: $userId, Token: $token")

                userId?.let { idNoNulo ->
                    val r = RetrofitClient.api.updateAmigoDeviceToken(idNoNulo, DeviceTokenPayload(token))
                    Log.d("MainViewModel", "Token enviado: ${r.code()}")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción al identificar al usuario", e)
            }
        }
    }

    fun startLocationUpdates() {
        if (escuchandoGps) return // evita duplicar la escucha al girar la pantalla
        escuchandoGps = true

        viewModelScope.launch {
            locationFlow.collect { result ->
                if (result is LocationResult.NewLocation) {
                    val location = result.location
                    Log.d("GPS", "Nueva ubicación: ${location.latitude}, ${location.longitude}")
                    userId?.let { idNoNulo ->
                        try {
                            val payload = LocationPayload(location.latitude, location.longitude)
                            val r = RetrofitClient.api.updateAmigoPosition(idNoNulo, payload)
                            Log.d("GPS", "Posición enviada: ${r.code()}")
                        } catch (e: Exception) {
                            Log.e("GPS", "Excepción al enviar la posición", e)
                        }
                    }
                } else if (result is LocationResult.ProviderDisabled) {
                    Log.w("GPS", "El proveedor de GPS está desactivado.")
                } else if (result is LocationResult.PermissionDenied) {
                    Log.e("GPS", "Permiso de ubicación denegado.")
                }
            }
        }
    }
}
