# Fragmentos

## 1. Introducción

Un **Fragment** es una **parte modular** de la interfaz de usuario de una Activity en Android. Permite dividir la UI en componentes reutilizables y dinámicos, facilitando la creación de aplicaciones más flexibles y adaptables a distintos tamaños de pantalla.

**Ventajas de usar Fragments:**

- Reutilización de componentes de UI.
- Mejor organización del código.
- Adaptabilidad a diferentes dispositivos (teléfonos, tablets, pantallas grandes).
- Facilita la navegación dentro de la misma Activity.

---

## 2. Qué es un Fragment

- Un **Fragment** es similar a una **Activity en miniatura**, pero no puede existir de forma independiente; siempre debe estar contenido en una **Activity**.
- Un Fragment tiene su **propio layout XML** y **ciclo de vida**, que se integra con el de la Activity que lo contiene.

---

## 3. Ciclo de vida de un Fragment

El ciclo de vida de un Fragment es similar al de una Activity, pero con algunos métodos adicionales:

```kotlin
onAttach()        → Se llama cuando el Fragment se asocia a la Activity
onCreate()        → Inicialización del Fragment (sin UI)
onCreateView()    → Inflar el layout del Fragment
onViewCreated()   → Inicialización de vistas dentro del Fragment
onStart()         → Fragment visible
onResume()        → Fragment activo y listo para interacción
onPause()         → Fragment pierde foco temporalmente
onStop()          → Fragment ya no es visible
onDestroyView()   → Limpiar referencias a la UI
onDestroy()       → Limpieza final de recursos
onDetach()        → Fragment desasociado de la Activity
```

Diagrama simplificado:

```kotlin
Activity -> Fragment
   |        |
 onCreate()  onAttach() -> onCreate() -> onCreateView() -> onViewCreated()
 onStart()   onStart()
 onResume()  onResume()
             onPause()
 onPause()   onStop()
 onStop()    onDestroyView() -> onDestroy() -> onDetach()
 onDestroy()

```

---

## 4. Crear un Fragment (Kotlin + XML)

### 4.1 Paso 1: Crear la clase Fragment

```kotlin
class ExampleFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflar el layout del Fragment
        return inflater.inflate(R.layout.fragment_example, container, false)
    }
}
```

![Captura de pantalla 2025-10-26 a las 22.17.32.png](Fragmentos_img/img1.png)

### 4.2 Paso 2: Crear el layout XML

**fragment_example.xml**

```kotlin
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:gravity="center">

    <TextView
        android:id="@+id/tvMessage"
        android:text="Hola desde el Fragment"
        android:textSize="18sp"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"/>
</LinearLayout>
```

---

## 5. Navigation Component

### 5.1 Configuración

1. Añadir dependencias en `build.gradle` (app):

```kotlin
implementation "androidx.navigation:navigation-fragment-ktx:2.7.1"
implementation "androidx.navigation:navigation-ui-ktx:2.7.1"
```

1. Crear un **Navigation Graph** (`res/navigation/nav_graph.xml`) con tus fragments:

```kotlin
<?xml version="1.0" encoding="utf-8"?>
<navigation xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    app:startDestination="@id/fragmentA">

    <fragment
        android:id="@+id/fragmentA"
        android:name="com.example.app.FragmentA"
        android:label="Fragment A">
        <action
            android:id="@+id/action_A_to_B"
            app:destination="@id/fragmentB" />
    </fragment>

    <fragment
        android:id="@+id/fragmentB"
        android:name="com.example.app.FragmentB"
        android:label="Fragment B" />
</navigation>
```

![Captura de pantalla 2025-10-26 a las 22.20.37.png](Fragmentos_img/img2.png)

### **5.2 Contenedor en la Activity**

```kotlin
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/navHostFragment"
    android:name="androidx.navigation.fragment.NavHostFragment"
    app:navGraph="@navigation/nav_graph"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

- `FragmentContainerView` reemplaza al antiguo `FrameLayout`.
- `app:navGraph` indica el **Navigation Graph**.

---

### 5.3 Navegar entre Fragments

En `FragmentA.kt`:

```kotlin
class FragmentA : Fragment(R.layout.fragment_a) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val button = view.findViewById<Button>(R.id.btnNext)
        button.setOnClickListener {
            findNavController().navigate(R.id.action_A_to_B)
        }
    }
}
```

- `findNavController()` obtiene el controlador de navegación asociado al fragment.
- La acción se define en el **Navigation Graph** (`action_A_to_B`).

Definimos los fragmentos y la navegación:

![Captura de pantalla 2025-10-26 a las 22.21.24.png](Fragmentos_img/img3.png)

Navegación:

![Captura de pantalla 2025-10-26 a las 22.21.43.png](Fragmentos_img/img4.png)

---

## 6. Comunicación Fragment ↔ Fragment (Navigation Safe Args)

Definimos un navhost en la activity principal remplazando un fragment layout que ponemos de referencia donde queremos que se muestren los fragmentos:

![Captura de pantalla 2025-10-26 a las 22.22.25.png](Fragmentos_img/img5.png)

1. Habilitar Safe Args en `build.gradle`:

```kotlin
plugins {
    id "androidx.navigation.safeargs.kotlin"
}
```

2. Definir **argumentos en el Navigation Graph**:

```kotlin
<fragment
    android:id="@+id/fragmentB"
    android:name="com.example.app.FragmentB">
    <argument
        android:name="message"
        app:argType="string" />
</fragment>
```

1. En `FragmentA.kt`:

```kotlin
val action = FragmentADirections.actionAToB("Hola desde A")
findNavController().navigate(action)
```

1. En `FragmentB.kt`:

```kotlin
val args: FragmentBArgs by navArgs()
val message = args.message
textView.text = message
```


## 7. Uso de ViewModels en Fragments

En Android, los **ViewModels** permiten almacenar y gestionar datos relacionados con la UI de manera **independiente del ciclo de vida** de la Activity o Fragment. Esto evita pérdidas de datos al rotar la pantalla o navegar entre fragments.

### 7.1 Tipos de ViewModel

### 1️⃣ ViewModel propio del Fragment

- Se crea con `by viewModels()` dentro del fragment.
- Su **alcance** es únicamente el fragmento.
- Se destruye cuando el fragmento se destruye.

```kotlin
class FragmentoA : Fragment() {

    private val fragmentoAViewModel: FragmentoAViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        fragmentoAViewModel.text.observe(viewLifecycleOwner) { value ->
            binding.tvMessage.text = value
        }
    }
}
```

> Ideal para datos locales al fragmento, como estado de widgets o variables temporales.
>

---

### 2️⃣ ViewModel compartido con la Activity

- Se crea con `by activityViewModels()` dentro del fragmento.
- Su **alcance** es la Activity y todos sus fragments.
- Permite **compartir datos entre fragments** de manera segura.

```kotlin
class FragmentoA : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnSend.setOnClickListener {
            mainViewModel.message.value = binding.etMessage.text.toString()
        }
    }
}
```

En otro fragmento (FragmentoB), se puede observar el mismo `mainViewModel`:

```kotlin
class FragmentoB : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mainViewModel.message.observe(viewLifecycleOwner) { value ->
            binding.tvMessage.text = value
        }
    }
}
```

---

### 7.2 Comparación de alcances

| Tipo de ViewModel | Creación | Alcance | Persistencia al rotar |
| --- | --- | --- | --- |
| Propio del Fragment | `by viewModels()` | Solo el Fragment | Sí, mientras exista el fragmento |
| Compartido con Activity | `by activityViewModels()` | Activity + Fragments | Sí, mientras exista la Activity |

### 7.3 Buenas prácticas

1. Usar **fragmento propio** para datos locales y temporales.
2. Usar **ViewModel compartido** para comunicación entre fragments o datos persistentes de la Activity.
3. Observar **LiveData** con `viewLifecycleOwner` para respetar el ciclo de vida del fragmento.
4. Evitar almacenar referencias a vistas o contextos dentro del ViewModel.

---

### 7.4 Ejemplo práctico integrado con Navigation

- FragmentoA envía un texto a FragmentoB usando **ViewModel compartido**:

```
// FragmentoA.kt
binding.btnSend.setOnClickListener {
    mainViewModel.message.value = binding.etMessage.text.toString()
    findNavController().navigate(R.id.action_fragmentoA_to_fragmentoB)
}

// FragmentoB.kt
mainViewModel.message.observe(viewLifecycleOwner) { msg ->
    binding.tvMessage.text = msg
}
```

Diagrama conceptual ASCII:

```kotlin
MainActivity
 ├─ NavHostFragment
 │    ├─ FragmentoA -> envía datos -> mainViewModel
 │    └─ FragmentoB -> observa datos <- mainViewModel
```

