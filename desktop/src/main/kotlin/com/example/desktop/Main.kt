package com.example.desktop

import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.imageio.ImageIO
import javax.swing.JFrame
import javax.swing.SwingUtilities

fun main() {
    SwingUtilities.invokeLater {
        val panel = DesktopGamePanel()
        val appIcon = runCatching {
            object {}.javaClass.getResourceAsStream("/ic_brand_icon_custom.png")?.use { ImageIO.read(it) }
        }.getOrNull()

        val frame = JFrame("Guts: Eclipse (PC Edition)").apply {
            defaultCloseOperation = JFrame.EXIT_ON_CLOSE
            if (appIcon != null) {
                iconImage = appIcon
            }
            contentPane = panel
            pack()
            setLocationRelativeTo(null)
            isResizable = true
            addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent?) {
                    panel.disposeResources()
                }
            })
        }
        frame.isVisible = true
        panel.requestFocusInWindow()
    }
}
