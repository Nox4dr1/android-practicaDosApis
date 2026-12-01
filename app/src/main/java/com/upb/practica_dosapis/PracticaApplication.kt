package com.upb.practica_dosapis

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

//* Se crea al abrir la app, antes que cualquier pantalla.
//Configura Coil para toda la app: así las fotos ya vistas también se ven sin internet.

class PracticaApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false)
            .build()
}