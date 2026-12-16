/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

import com.formdev.flatlaf.intellijthemes.materialthemeuilite.FlatMTLightOwlIJTheme;
import com.mycompany.oscarmartin_tarea22.view.VentanaPrincipal;

/**
 *
 * @author osqui
 */
public class Main {
    
        public static void main(String args[]) {
        
        //Esto me permite que el icono y titulo aparezca arriba a la izquierda
        System.setProperty("flatlaf.useWindowDecorations", "false");
        
        //Pongo el tema claro antes de crear la ventana para que la aplicacion se consistente
        FlatMTLightOwlIJTheme.setup();
        
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
    
}
