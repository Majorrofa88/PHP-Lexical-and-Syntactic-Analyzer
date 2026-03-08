0001<?php
0002// Definimos un array con las palabras posibles para el juego
0003$palabras = ["compiladores", "sintaxis", "semantica"]; 
0004
0005// Seleccionamos aleatoriamente una palabra secreta de la lista
0006$palabra_secreta = $palabras[array_rand($palabras)]; 
0007 
0008// Establecemos el número de intentos permitidos
0009$intentos = 6; // Número total de intentos que el jugador tiene para adivinar
0010
0011// Inicializamos la variable que muestra las letras acertadas como guiones bajos
0012$letras_acertadas = str_repeat('_', strlen($palabra_secreta)); 
0013// Creamos un array para almacenar las letras que ya se han utilizado
0014$letras_usadas = []; 
0015
0016// Mostramos un mensaje de bienvenida y la palabra actual (oculta)
0017echo "¡Bienvenido al juego del ahorcado!\nPalabra: " . implode(' ', str_split($letras_acertadas)) . "\n";
0018 
0019// Iniciamos el bucle principal del juego
0020while ($intentos > 0 && $letras_acertadas != $palabra_secreta) {
0021	// Mostramos los intentos restantes y las letras que ya se han usado
0022    echo "Tienes $intentos intentos restantes.\nLetras usadas: " . implode(', ', $letras_usadas) . "\n";
0023    // Pedimos al usuario que ingrese una letra
0024	// Convertimos la letra a minúsculas y eliminamos espacios
0025    $letra = strtolower(trim(readline("Ingresa una letra: "))); 
0026    
0027    // Verificamos si la entrada es válida
0028    if (strlen($letra) != 1 || !ctype_alpha($letra) || in_array($letra, $letras_usadas)) {
0029        echo "Entrada inválida o letra ya usada.\n";
0030		// Volvemos al inicio del bucle para pedir otra letra
0031        continue; 
0032    }
0033    
0034    // Agregamos la letra ingresada a la lista de letras usadas
0035	// Añadimos la letra a la lista de letras utilizadas
0036    $letras_usadas[] = $letra; 
0037    // Comprobamos si la letra está en la palabra secreta
0038    if (strpos($palabra_secreta, $letra) !== false) {
0039        // Si la letra es correcta, actualizamos las letras acertadas
0040        for ($i = 0; $i < strlen($palabra_secreta); $i++) {
0041            if ($palabra_secreta[$i] == $letra) {
0042				// Actualizamos la letra acertada en la posición correspondiente
0043                $letras_acertadas[$i] = $letra; 
0044            }
0045        }
0046    } else {
0047        // Si la letra es incorrecta, disminuimos el número de intentos
0048		// Restamos un intento si la letra no está en la palabra secreta
0049        $intentos--; 
0050    }
0051    // Mostramos la palabra actual con las letras acertadas
0052    echo "Palabra: " . implode(' ', str_split($letras_acertadas)) . "\n";
0053}
0054// Al finalizar, mostramos si el usuario ganó o perdió
0055echo $letras_acertadas == $palabra_secreta ? "¡Felicidades! Adivinaste: $palabra_secreta\n" : "Perdiste. Era: $palabra_secreta\n";
0056?>