# Metrónomo
Como bien dice el nombre, esta aplicación es un simple metrónomo.
Sencilla y nace para suplir una necesidad, y es que no encuentro ninguna app 
en móvil que no tenga anuncios, por tanto, he desarrollado una propia.

## Visual: 
| Tema claro | | Tema oscuro |
| :---: | :---: | :---: |
| <img src="docs/metronomo-tema-claro.png" width="260" alt="Aplicación en tema claro"> | &nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/metronomo-tema-oscuro.png" width="260" alt="Aplicación en tema oscuro"> |


La aplicación cuenta con una interfaz muy simple, en constante cambio y mejora.
Por el momento, hay cinco partes principales: 

* **Selector de compás:** por el momento tan solo deja elegir entre _3/4_, _4/4_, y _Sin acento_. Reproduce un clic de acento al principio de cada compás.
* **Metrónomo con aguja móvil:** un pequeño detalle es que la aguja oscila como si de un metrónomo real se tratara.
* **Visualizador de BPM:** un número en grande para visualizar los cambios en el BPM.
* **Selector de BPM:** tanto con un _Slider_ como con dos botones para ajustes finos _(Incrementos y decrementos en 1)_
* **Botón Play y Pausa**

## Detalles técnicos: 
La aplicación está desarrollada para Android nativo utilizando **Kotlin** como lenguaje de programación.
Para la parte visual utiliza Jetpack Compose.
La arquitectura del proyecto sigue un modelo MVVM, separado en:  


- engine (lógica) 
- ui (pantallas y VM)

### Lógica: 
Utiliza SoundPool para reproducir los sonidos.

---
### Bugs que tengo que resolver: 
Hay un error de acoplamiento de sonido cuando el BPM es muy alto, haciendo que el sonido general de la aplicación baje considerablemente.

### ¿Qué depara el futuro? 
Este es un pequeño proyecto personal que se encuentra activo y en constante cambio. 

#### Principales objetivos futuros:
* Más compases elegibles. 
* El peso de la aguja será el selector de BPM. 
* Rediseño del metrónomo.
* Rediseño de la interfaz.
* Opción de guardar presets.
* Opción de cambiar el sonido del metrónomo.
* Más ideas que se me irán ocurriendo. 
