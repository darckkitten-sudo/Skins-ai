package com.example.texture

import android.graphics.Bitmap

class PixelCanvas(
    val width: Int = UVMapper.SKIN_SIZE,
    val height: Int = UVMapper.SKIN_SIZE,
    val pixels: IntArray = IntArray(width * height) { 0 }
) {
    fun getPixel(x: Int, y: Int): Int {
        if (x !in 0 until width || y !in 0 until height) return 0
        return pixels[y * width + x]
    }

    fun setPixel(x: Int, y: Int, argb: Int) {
        if (x !in 0 until width || y !in 0 until height) return
        pixels[y * width + x] = argb
    }

    fun fillRect(rect: UvRect, argb: Int) {
        for (dy in 0 until rect.height) {
            for (dx in 0 until rect.width) {
                setPixel(rect.x + dx, rect.y + dy, argb)
            }
        }
    }

    fun setLocalPixel(rect: UvRect, localX: Int, localY: Int, argb: Int) {
        if (localX !in 0 until rect.width || localY !in 0 until rect.height) return
        setPixel(rect.x + localX, rect.y + localY, argb)
    }

    fun fillLocalRect(rect: UvRect, lx: Int, ly: Int, w: Int, h: Int, argb: Int) {
        for (dy in 0 until h) {
            for (dx in 0 until w) {
                setLocalPixel(rect, lx + dx, ly + dy, argb)
            }
        }
    }

    fun clearRect(rect: UvRect) {
        fillRect(rect, 0)
    }

    fun copy(): PixelCanvas = PixelCanvas(width, height, pixels.copyOf())

    fun toBitmap(targetSize: Int = UVMapper.SKIN_SIZE): Bitmap {
        val baseBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        baseBitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        if (targetSize == width && targetSize == height) {
            return baseBitmap
        }
        val scaled = Bitmap.createScaledBitmap(baseBitmap, targetSize, targetSize, false)
        baseBitmap.recycle()
        return scaled
    }

    companion object {
        fun fromBitmap(bitmap: Bitmap): PixelCanvas {
            val source = if (bitmap.width == UVMapper.SKIN_SIZE && bitmap.height == UVMapper.SKIN_SIZE) {
                bitmap
            } else {
                Bitmap.createScaledBitmap(bitmap, UVMapper.SKIN_SIZE, UVMapper.SKIN_SIZE, false)
            }
            val arr = IntArray(UVMapper.SKIN_SIZE * UVMapper.SKIN_SIZE)
            source.getPixels(arr, 0, UVMapper.SKIN_SIZE, 0, 0, UVMapper.SKIN_SIZE, UVMapper.SKIN_SIZE)
            if (source !== bitmap) source.recycle()
            return PixelCanvas(UVMapper.SKIN_SIZE, UVMapper.SKIN_SIZE, arr)
        }
    }
}
