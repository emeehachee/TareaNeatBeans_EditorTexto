/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oscarmartin_tarea22.logica;

import com.mycompany.oscarmartin_tarea22.view.VentanaPrincipal;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.print.PrinterException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.UndoableEditEvent;
import javax.swing.event.UndoableEditListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledEditorKit;
import javax.swing.undo.UndoManager;
    
/**
 *
 * @author osqui
 */
public class GestionArchivos {
    
    private final VentanaPrincipal vistaPrincipal;
    
    //Gestor de historial sirve para almacenar las modificaiones que se haga en el textPane(en mi caso)
    //Es decir si se escribe hola se pone "hola", si se borra la a guarda que se ha borrado la a y guarda "hol"
    //He elegido UndoManager porque guarda los cambios que hacemos en el texto y nos permite deshacerlos o rehacerlos, tambien podria haber guardado 
    //los cambios en una lista, pero con UndoManager es mas fácil porque Java ya tiene los metodos para hacerlo
    private UndoManager undoManager;
    
    //Arhcivo actual que se esta editando
    private File archivoActual;
    
    //Sirve para guarda una copia del ultimo texto guardado o abierto para comprobar si hay cambios sin guardar y, si los hay, muestro el asterisco
    //en el titulo y para comprobar si hay cambios sin guardar
    private String textoGuardado;

    public GestionArchivos(VentanaPrincipal vista) {
        this.vistaPrincipal = vista;
        this.archivoActual = null;
        this.textoGuardado = "";
        this.undoManager = new UndoManager();
        
        //Llamo a estos metodos en el construcro para que se regiestren sus escuchadores nada mas se abra la aplicacion
        //DocumentListener detecta los cambios para actualizar los contadores y el titulo
        //UndoableEditListener registra los cambios en el UndoManager para deshacer y rehacer   
        //Para que se registre el historial de modificaciones
        deshacerYRehacer();
        
        //Para que se actualicen automaticamente los contadores y el asterisco
        activarContador();
        
        //para que aparezca "Sin titulo" desde que se abre la aplicacion
        actualizarTitulo();
        
        //Nuevo
        this.vistaPrincipal.addNuevoListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nuevo();
            }
        });
        
        //Abrir
        this.vistaPrincipal.addAbrirListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrir();
            }
        });
        
        //Guardar
        this.vistaPrincipal.addGuardarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        
        //Guardar como
        this.vistaPrincipal.addGuardarComoListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarComo();
            }
        });
        
        //Salir
        this.vistaPrincipal.addSalirListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salir();
            }
        }); 
        
        //Copiar
        this.vistaPrincipal.addCopiarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vista.copiar();
            }
        });
        
        //Cortar
        this.vistaPrincipal.addCortarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vista.cortar();
            }
        });
        
        //Pegar
        this.vistaPrincipal.addPegarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vista.pegar();
            }
        });
        
        //Deshacer
        this.vistaPrincipal.addDeshacerListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deshacer();
            }
        });
        
        //Rehacer
        this.vistaPrincipal.addRehacerListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
               rehacer();
            }
        });
        
        //Buscar
        this.vistaPrincipal.addBuscarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscar();
            }
        });
        
        //Reemplazar
        this.vistaPrincipal.addReemplazarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reemplazar();
            }
        });
        
        //Negrita
        this.vistaPrincipal.addNegritaListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {        
               aplicarNegrita();
            }
        });

        //Cursiva
        this.vistaPrincipal.addCursivaListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //StyledEditorKit es la caja de herramientas general de Java Swing que gestiona todo el tema de estilos y formatos en un texto
                //ItalicAction es una clase interna de StyledEditorKit para activar/desctivar la cursiva
                StyledEditorKit.ItalicAction cursiva = new StyledEditorKit.ItalicAction();
                aplicarFormato(cursiva);
            }
        });

        //Subrayado
        this.vistaPrincipal.addSubrayadoListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //UnderlineAction es una clase interna de StyledEditorKit para activar/desctivar el subrayado
                StyledEditorKit.UnderlineAction subrayado = new StyledEditorKit.UnderlineAction();
                aplicarFormato(subrayado);
            }
        });

        //Fuente
        this.vistaPrincipal.addFuenteListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //Compruebo si se estan actualizando los controles de formato en fuente, tamaño y color porque al modificar sus valores
                //mediante codigo tambien se ejecutan sus listeners, en negrita, cursiva y subrayado no es necesario porque
                //setSelected() no ejecuta el ActionListener

                //Solo aplico la fuente si el usuario la ha cambiado, no cuando se actualiza automaticamente el JComboBox (por el metodo de actualizarFormato)
                if(!vistaPrincipal.isActualizandoFormato()){
                    aplicarFuente();
                }
            }
        });

        //Tamaño
        this.vistaPrincipal.addTamanioListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                
                //Evito modificar el tamaño del texto cuando solo estoy actualizando el valor del spinner
                if(!vistaPrincipal.isActualizandoFormato()){
                    //Recojo el tamaño
                    int tamanio = vistaPrincipal.getTamanioSeleccionado();

                    //FontSizeAction es una clase interna de StyledEditorKit para cambiar el tamaño de la letra
                    StyledEditorKit.FontSizeAction tamanioLetra = new StyledEditorKit.FontSizeAction("Tamaño", tamanio);
                    aplicarFormato(tamanioLetra);                    
                }
            }
        });
        
        //Color
        this.vistaPrincipal.addColorListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
                //Evito modificar el color del texto cuando solo estoy actualizando el valor del JComboBox
                if(!vistaPrincipal.isActualizandoFormato()){
                    //Recojo el color
                    Color color = vistaPrincipal.cambiarColorTexto();

                    //ForegroundAction es una clase interna de StyledEditorKit para cambiar el color de la letra
                    StyledEditorKit.ForegroundAction colorLetra = new StyledEditorKit.ForegroundAction("Color", color);
                     if(Color.BLACK.equals(color) || Color.WHITE.equals(color)){
                         
                         //Elimino el color fijo para utilizar el color del tema
                        vistaPrincipal.getTextPane().getInputAttributes().removeAttribute(StyleConstants.Foreground);
                        
                        vistaPrincipal.getTextPane().requestFocusInWindow();
                    }else{
                        aplicarFormato(colorLetra);
                    }            
                }
            }
        });
        
        //Cerrar ventana
        vistaPrincipal.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
            
        //Imprimir
        this.vistaPrincipal.addImprimirListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                imprimir();
            }
        });
        
    }
    
    //Metodo para crear la ventana para elegir un archivo y devuelve el archivo que se ha seleccionado
    public File crearSelector(boolean guardar){
        
        JFileChooser fc = new JFileChooser();
        
        //Filtro para poder trabajar unicamente con archivos de texto
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos de texto", "txt");
        fc.setFileFilter(filtro);
        
        //Para quitar la opcion de "todos los archivos"
        fc.setAcceptAllFileFilterUsed(false);
        
        //Variable para almacenar la respueta del usuario en el cuadro de dialogo
        int res;

        //Muestro el selector correspondiente a la accion
        if(guardar){
            res = fc.showSaveDialog(vistaPrincipal);
        }else{
            res = fc.showOpenDialog(vistaPrincipal);
        }
        
        // Si el usuario acepta devuelve el archivo seleccionado (objeto File)
        if (res == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile();
        }
         
        //Si no,no devuelvo nada
        return null;
    }
    
    //Metodo para abrir un nuevo archivo
    public void nuevo(){
        
        //Compruebo que no haya cambios pendientes de guardar  y si se puede continuar 
        //en base a si el usuario da a guardar,no guardar, cancelar...
        if(comprobarCambios()){
            //Pongo el texto del cuadro a 0
            this.vistaPrincipal.setTexto("");
            
            //Restablezco las variables de la clase
            archivoActual=null;
            textoGuardado="";
            
            //Limpio el historial de modificaciones del documento anterior
            undoManager.discardAllEdits();
            
            //Actualizo el titulo de la ventan
            actualizarTitulo();        
            
        } 
    }
    
    //Metodo para abrir un archivo ya existente
    public void abrir(){
        
        //Compruebo que no haya cambios pendientes de guardar y si se puede continuar
        if (comprobarCambios()) {
            
            //Cojo el archivo que ha seleccionado el usaurio, false para mostrar el dialogo de apertura
            File archivo = crearSelector(false);
            
            //Si no es null..
            if(archivo != null) {
                // Compruebo que sea un archivo .txt
                if(archivo.getName().toLowerCase().endsWith(".txt")) {

                    // Compruebo que exista y pueda leerse
                    if(archivo.exists() && archivo.isFile() && archivo.canRead()) {

                        try(BufferedReader in = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
                            
                            //Contenido y caracteres actuales del archivo
                            String contenido = "";
                            int caracter;

                            // Leo caracter a carácter
                            while((caracter = in.read()) != -1) {
                                contenido = contenido + (char) caracter;
                            }
                            
                            //Seteo el texto leido
                            vistaPrincipal.setTexto(contenido);
                            
                            //Guardo la informacion en las variables de la clase
                            archivoActual = archivo;
                            textoGuardado = contenido;
                            
                            //Limpio el historial de modificaciones del documento anterior
                            undoManager.discardAllEdits();
                            
                            //Actualizo el titulo de la ventana
                            actualizarTitulo();

                        }catch (IOException e) {
                            //Muestra un JOptionPane.showMeassageDialog con el mensaje de error
                            vistaPrincipal.mostrarAviso("Error al abrir: " + e.getMessage(), "ERROR");
                        }

                    }else {
                        vistaPrincipal.mostrarAviso("El archivo no existe o no se puede leer", "ERROR");
                    }
                
                //Si no es .txt, aviso al usuario
                }else {
                    vistaPrincipal.mostrarAviso("Solo se permiten archivos de texto (.txt)", "ERROR");
                }
            }
        }       
    }
    
    //Metodo para guardar
    public boolean guardar(){
        //Si no habia un archivo asociado, llamo a guardarComo
        if(archivoActual==null){
            //Miro si se ha guardado correctamente
            boolean guardado = guardarComo();
            return guardado;
        }else {
            // Si ya existe un archivo asociado, guardo directamente en el
            boolean guardado = escribirArchivo(archivoActual);
            return guardado;
        }
    }
    
    //Metodo para guardarComo
    public boolean guardarComo(){
        
        //Abro el jFileChooser para que el usuario elija donde guardar el archivo y con que nombre,true para mostrar el dialogo de guardado
        File archivo= crearSelector(true);
        
        //Si no se ha seleccionado archivo..
        if (archivo== null) {
            return false;
        }
        
        //Añadir .txt cuando falte
        if(!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new File(archivo.getAbsolutePath() + ".txt");
        }
        
        //Si el archivo existe
        if(archivo.exists()){
            boolean confirmar = this.vistaPrincipal.mostrarConfirmacion("El archivo ya existe ¿Quieres sobrescribirlo?");
            
            if(!confirmar){
                return false;
            }  
        }
        //Si escribir el archivo en el fichero ha ido bien..
        boolean guardado = escribirArchivo(archivo);
        return guardado;  
    }
    
    //Escribir el archivo en el fichero
    public boolean escribirArchivo(File archivo) {

        //Compruebo que puede escribirse
        if(archivo.exists()&& (!archivo.isFile() || !archivo.canWrite())) {
            this.vistaPrincipal.mostrarAviso("No se puede escribir en el archivo", "ERROR");
            return false;
        }
        
        try(BufferedWriter out = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))){
            
            //Escribo en el fichero el texto del jTextPane
            out.write(this.vistaPrincipal.getTexto());
            
            //Actualizo las variables de la clase
            archivoActual = archivo;
            textoGuardado = this.vistaPrincipal.getTexto();
            
            //Actualizo el titulo
            actualizarTitulo();

            return true;
            
        }catch(IOException e) {
            this.vistaPrincipal.mostrarAviso("Error al guardar: " +e.getMessage(),"ERROR");
            return false;
        }
    }
        
    //Metodo para comprobar si hay cambios sin guardar cambios
    public boolean comprobarCambios() {
        
        //Recojo el texto actual del jTextPane
        String textoActual = this.vistaPrincipal.getTexto();

        // Si el texto sigue igual no pregunto ( es decir, ambos vacios)
        if (textoActual.equals(textoGuardado)) {
            //True porque no hay nada que guardar , todo ha ido bien
            return true;
        }
        
        
        //"Superpone" un borde rojo en el jTextpPane para que aviso 
        this.vistaPrincipal.cambiarBordeEditor(true);
        
        //Muestro el aviso y recojo la respuesta del usuario
        int respuesta = this.vistaPrincipal.mostrarAvisoCambios();
        
        //Quito el borde de advertencia
        this.vistaPrincipal.cambiarBordeEditor(false);
        
        //Miro la respuesta para saber si llamo a otro metodo, si continuo o si no continuo
        if(respuesta==0) {
            //Llamo al metodo guardar
            return guardar();
        }

        if(respuesta==1) {
            //Continua sin guardar
            return true;
        }
        
        if(respuesta==2){
            //No continua y deja seguir editando el mismo archivo
            return false;
        }
        
        //Si llega hasta aqui, no continua
        return false;
    }

    //Metodo para salir
    public void salir() {
        
        //Compruebo si hay cambios pendientes y si el usuario permite salir
        if(comprobarCambios()) {
            this.vistaPrincipal.dispose();
        }
    }

    //Metodo para actualizar el titulo de la ventana
    public void actualizarTitulo() {
        String titulo;
        
        //Si no hay archivo actual -> sin titulo
        if(archivoActual==null) {
            titulo="Sin titulo";
        }else{
            //Si hay -> el nombre del archivo
            titulo=archivoActual.getName();
        }
        
        //Compruebo si hay cambios sin guardar para añadir el asterisco 
        if(!this.vistaPrincipal.getTexto().equals(textoGuardado)){
            titulo=titulo+" *";
        }
        
        //Actualizo el titulo
        this.vistaPrincipal.setTitle(titulo);
    }  
    
    //Metodo para conectar el JTextPane con el UndoManager
    public void deshacerYRehacer(){
        //Recogo el componentente JTextPane
        JTextPane pane = this.vistaPrincipal.getTextPane();
        
         //Conecto el documento del JTextArea con el listener
         //Se obtiene el objeto Document que utiliza el JTextPane para gestionar su contenido
         //Listener(addUndoableEditListener) que detecta las modificaciones
        pane.getDocument().addUndoableEditListener(new UndoableEditListener() {
            @Override
            public void undoableEditHappened(UndoableEditEvent e) {
                //Guardo cada cambio en el UndoManager
                //e.getEdit() obtiene la modificacion que acaba de hacerse
                //y la guarda en el historial del UndoManager
                undoManager.addEdit(e.getEdit());
            }
        });    
    }
    
    //Metodo para deshacer
    public void deshacer() {
        //Compruebo primero si existe algun cambio que pueda deshacerse
        if(undoManager.canUndo()) {
            //Se deshace la ultima modificaciun registrada
            undoManager.undo();
        }
    }

    //Metodo para rehacer
    public void rehacer() {   
        //Compruebo primero si existe algun cambio que pueda rehacer
        if(undoManager.canRedo()) {
            //Se vuelve a aplicar la ultima modificaciun deshecha
            undoManager.redo();
        }
    }
    
    //Metodo par buscar una cadena
    public void buscar(){
        //Se obtiene la cadena
        String cadena = vistaPrincipal.getCadenaBuscar();

        if (cadena==null || cadena.isEmpty()) {
            vistaPrincipal.mostrarAviso("La cadena a buscar está vacía", "ERROR");
        }else {
            String texto = vistaPrincipal.getTexto();

            if (texto.contains(cadena)) {
                vistaPrincipal.mostrarAviso("La cadena se ha encontrado", "ENCONTRADA");
            }else {
                vistaPrincipal.mostrarAviso("La cadena no se ha encontrado", "ERROR");
            }
        }   
    }
    
    //Metodo para reemplazar la cadena que se ha encontrado 
    public void reemplazar(){
        String cadena = vistaPrincipal.getCadenaBuscar();

        if(cadena==null || cadena.isEmpty()) {
            vistaPrincipal.mostrarAviso("La cadena a buscar está vacía", "ERROR");
        }else {
            String texto = vistaPrincipal.getTexto();

            if (!texto.contains(cadena)) {
                vistaPrincipal.mostrarAviso("La cadena no se ha encontrado", "ERROR");
            } else {
                vistaPrincipal.mostrarAviso("La cadena se ha encontrado", "ENCONTRADA");
                
                //Recogo la cadena por la que se quiere reemplazar 
                String nuevaCadena = this.vistaPrincipal.getCadenaReemplazar();

                //Si la cadena esta vacia no hago nada
                if(nuevaCadena!=null){
                    //Cuento las coincidencias
                    int contador=0;

                    //Busca la primera vez que apareca el contenido de "cadena" dentro de texto y guarda la posicion
                    int posicion=texto.indexOf(cadena);

                    while(posicion!=-1) {
                        contador++;

                        //Busco la siguiente coincidencia
                        //cadena=Palabra a encontrar
                        //posicion+ cadena.length= desde que posicion se quiere empezar a buscar, para que empieze a buscar despues de la palabra encontrada
                        posicion=texto.indexOf(cadena, posicion + cadena.length());
                    }

                    //Reemplazo todas las coincidencias
                    String textoNuevo=texto.replace(cadena, nuevaCadena);
                    
                    //Seteo el nuevo texto con el texto reemplazado
                    this.vistaPrincipal.setTexto(textoNuevo);

                    this.vistaPrincipal.mostrarAviso("Se han reemplazado " + contador + " coincidencias", "REEMPLAZADAS");
                }        
            }
        }
    }
    
    //Metodo para activar el contador, activa un escuchador que detecta cualquier modificacion en el texto que se haya realizado
    public void activarContador() {
    
        //Uso DocumentLister en vez de KeyListener para que no me de fallo o errores en los contadores si se rehalizan acciones desde el menu
        //DocumentListener detecta los cambios directamente en el texto, le da igual como se hagan (no hace falta manejor el porblema de delete en KeyListener)
        //Uso Listener porque no exite DocumentAdapter
        vistaPrincipal.getTextPane().getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                contadorPalabrasLineasCaracteres();
                //Lo llamo para que aparezca el * cuando se escribe texto (cambios sin guardar)
                actualizarTitulo();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                contadorPalabrasLineasCaracteres();
                //Aqui igual pero para borra
                actualizarTitulo();
            }
               
            //No se usa porque contiene informacion de los cambios y no la necesito
            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
    }
    
    //Metodo para actualizar el contador de palabras, lineas y caracteres
    public void contadorPalabrasLineasCaracteres(){
        String texto = vistaPrincipal.getTexto();
         
        int lineas=0;
        int palabras=0;
        int caracteres=0;
        
        
        if(!texto.isEmpty()){
            //Nada mas que se escribe un caracter, ya es una lina
            lineas=1;
            
            //Recorro el texto
            for (int i=0; i<texto.length(); i++) {
                //Lineas: si es un salto de linea, sumo una linea
                if (texto.charAt(i)=='\n') {
                    lineas++;
                }
                
                //Caracteres: se suma un caracter simpre que no sea salto de lineo o retorno de linea (r)
                if (texto.charAt(i)!='\n' && texto.charAt(i)!='\r') {
                    caracteres++;
                }
            }

            String textoLimpio=texto.trim();

            if (!textoLimpio.isEmpty()) {
                //Palabras: se divide por el espacio en blanco y se cuentan cuantas separaciones hay (array) , sacamos la cantidad
                palabras=textoLimpio.split("\\s+").length;
            }
        }   
        
        vistaPrincipal.setLineas(lineas);
        vistaPrincipal.setPalabras(palabras);
        vistaPrincipal.setCaracteres(caracteres); 
    }
    
    //Metodo para impirmir 
    public void imprimir(){
        //Necesario el try-catch porque print() puede lanzar una excpecion de tipo PrinterException
        try{
            //Se recoge el textPane y se abre el dialogo de impresion del documento (print())
            this.vistaPrincipal.getTextPane().print();
        }catch(PrinterException e){
            this.vistaPrincipal.mostrarAviso("Error al imprimir el documento: " + e.getMessage(), "ERROR");
        }
    } 
    
    //Metodo para aplicar el formato (Cursiva, subrayado, colorTexto y tamaño letra)
    public void aplicarFormato(Action accion) {
        
        //Creo un evento(objeto que representa una accion que ha ocurrido en la interfaz grafica) 
        //indicando que la accion se realiza sobre el JTextPane
        //ActionEvent.ACTION_PERFORMED -> indica que se ha producida una acion
        //"formato" -> nombre (id) de la accion
        ActionEvent evento = new ActionEvent(this.vistaPrincipal.getTextPane(),ActionEvent.ACTION_PERFORMED,"formato");
        
        //Ejetcuto la accion con el formato recibido
        accion.actionPerformed(evento);
        
        //Volver a aplicar el foco en el campo, que al seleccionar la fuente, desaparecia
        this.vistaPrincipal.getTextPane().requestFocusInWindow();
    }
    
    
    //Metodo para aplicar la fuente de letra seleccionada
    public void aplicarFuente(){
        //Obtengo la fuente seleccionada por el usuario           
        String fuente = this.vistaPrincipal.getFuenteSeleccionada();
        
        //Creo un conjunto de atributos para modificar el formato del texto
        SimpleAttributeSet atributos = new SimpleAttributeSet();
        
        //Establezco la fuente seleccionada en los atributos
        StyleConstants.setFontFamily(atributos, fuente);
        
        //Aplico los atributos sin eliminar los formatos anteriores (false)
        this.vistaPrincipal.getTextPane().setCharacterAttributes(atributos, false);
                
        this.vistaPrincipal.getTextPane().requestFocusInWindow();
    }
    
    //Metodo para aplicar la negrita al texto
    public void aplicarNegrita(){
        //Creo un conjunto de atributos de formato
        SimpleAttributeSet atributos = new SimpleAttributeSet();

        //Activo o desactivo la negrita segun el estado del boton
        StyleConstants.setBold(atributos, vistaPrincipal.isNegritaSeleccionada());

        //Aplico los atributos sin eliminar los demas formatos
        vistaPrincipal.getTextPane().setCharacterAttributes(atributos, false);

        //Devuelvo el foco al editor
        vistaPrincipal.getTextPane().requestFocusInWindow();
        
    }
    
}
