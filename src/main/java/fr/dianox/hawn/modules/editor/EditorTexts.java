package fr.dianox.hawn.modules.editor;

import fr.dianox.hawn.utility.Translations;
import org.bukkit.ChatColor;

import java.util.HashMap;
import java.util.Map;

/**
 * The texts of the editor (since 1.9.0), in the languages of Hawn. They are not written in Translations/ with the texts of
 * the players; a key editor.&lt;key&gt; added there replaces them.
 */
final class EditorTexts {

	private static final String[] CODES = {"en_US", "fr_FR", "de_DE", "nl_NL", "es_ES", "it_IT", "pt_BR"};
	private static final Map<String, String[]> TEXTS = new HashMap<>();

	private EditorTexts() {}

	static String get(String code, String key, String... args) {
		String text = Translations.get("editor." + key, code);
		if (text == null) {
			String[] all = TEXTS.get(key);
			if (all == null) return key;
			text = all[0];
			for (int i = 0; i < CODES.length; i++) {
				if (CODES[i].equals(code)) text = all[i];
			}
		}
		// The colours first: what is written in a file is shown as it is
		text = ChatColor.translateAlternateColorCodes('&', text);
		for (int i = 0; i < args.length; i++) text = text.replace("{" + i + "}", args[i]);
		return text;
	}

	private static void add(String key, String en, String fr, String de, String nl, String es, String it, String pt) {
		TEXTS.put(key, new String[] {en, fr, de, nl, es, it, pt});
	}

	static {
		add("prefix", "&6Hawn &8\u00bb &7", "&6Hawn &8\u00bb &7", "&6Hawn &8\u00bb &7", "&6Hawn &8\u00bb &7", "&6Hawn &8\u00bb &7", "&6Hawn &8\u00bb &7", "&6Hawn &8\u00bb &7");

		// The titles of the pages
		add("title-menus", "&8Menus", "&8Menus", "&8Menüs", "&8Menu's", "&8Menús", "&8Menu", "&8Menus");
		add("title-menu", "&8Menu {0}", "&8Menu {0}", "&8Menü {0}", "&8Menu {0}", "&8Menú {0}", "&8Menu {0}", "&8Menu {0}");
		add("title-move", "&8Click where it goes", "&8Clique où le mettre", "&8Klicke auf den neuen Platz", "&8Klik waar het heen moet", "&8Haz clic donde va", "&8Clicca dove metterlo", "&8Clique onde colocar");
		add("title-copy", "&8Click where to copy it", "&8Clique où le copier", "&8Klicke, wohin kopiert wird", "&8Klik waar de kopie komt", "&8Haz clic donde copiarlo", "&8Clicca dove copiarlo", "&8Clique onde copiar");
		add("title-place", "&8Click where to put it", "&8Clique où le poser", "&8Klicke, wohin es soll", "&8Klik waar je het plaatst", "&8Haz clic donde ponerlo", "&8Clicca dove posarlo", "&8Clique onde pôr");
		add("title-item", "&8Item {0}", "&8Objet {0}", "&8Item {0}", "&8Item {0}", "&8Objeto {0}", "&8Oggetto {0}", "&8Item {0}");
		add("title-several", "&8Items of slot {0}", "&8Objets de la case {0}", "&8Items von Platz {0}", "&8Items van vak {0}", "&8Objetos de la casilla {0}", "&8Oggetti dello slot {0}", "&8Itens do espaço {0}");
		add("title-list", "&8{0}", "&8{0}", "&8{0}", "&8{0}", "&8{0}", "&8{0}", "&8{0}");
		add("title-actions", "&8Which action?", "&8Quelle action ?", "&8Welche Aktion?", "&8Welke actie?", "&8¿Qué acción?", "&8Quale azione?", "&8Qual ação?");
		add("title-join", "&8{0}", "&8{0}", "&8{0}", "&8{0}", "&8{0}", "&8{0}", "&8{0}");
		add("join-items", "Join items", "Objets de join", "Join-Items", "Join-items", "Objetos de entrada", "Oggetti di ingresso", "Itens de entrada");

		// The buttons of every page
		add("back", "&cBack", "&cRetour", "&cZurück", "&cTerug", "&cVolver", "&cIndietro", "&cVoltar");
		add("cancel", "&cCancel", "&cAnnuler", "&cAbbrechen", "&cAnnuleren", "&cCancelar", "&cAnnulla", "&cCancelar");
		add("close", "&cClose", "&cFermer", "&cSchließen", "&cSluiten", "&cCerrar", "&cChiudi", "&cFechar");
		add("previous", "&ePrevious page", "&ePage précédente", "&eVorherige Seite", "&eVorige pagina", "&ePágina anterior", "&ePagina precedente", "&ePágina anterior");
		add("next", "&eNext page", "&ePage suivante", "&eNächste Seite", "&eVolgende pagina", "&ePágina siguiente", "&ePagina successiva", "&ePróxima página");
		add("add", "&aAdd", "&aAjouter", "&aHinzufügen", "&aToevoegen", "&aAñadir", "&aAggiungi", "&aAdicionar");
		add("add-text", "A new line, written in the chat", "Une nouvelle ligne, écrite dans le chat", "Eine neue Zeile, im Chat geschrieben", "Een nieuwe regel, in de chat getypt", "Una línea nueva, escrita en el chat", "Una nuova riga, scritta in chat", "Uma nova linha, escrita no chat");
		add("add-action", "Choose what it does", "Choisis ce que ça fait", "Wähle, was passiert", "Kies wat het doet", "Elige lo que hace", "Scegli cosa fa", "Escolha o que faz");
		add("add-condition", "For example: permission: vip.menu", "Par exemple : permission: vip.menu", "Zum Beispiel: permission: vip.menu", "Bijvoorbeeld: permission: vip.menu", "Por ejemplo: permission: vip.menu", "Per esempio: permission: vip.menu", "Por exemplo: permission: vip.menu");
		add("add-command", "The command that opens the menu", "La commande qui ouvre le menu", "Der Befehl, der das Menü öffnet", "Het commando dat het menu opent", "El comando que abre el menú", "Il comando che apre il menu", "O comando que abre o menu");

		// What the clicks do
		add("hint-open", "Click to open", "Clique pour ouvrir", "Klicke zum Öffnen", "Klik om te openen", "Haz clic para abrir", "Clicca per aprire", "Clique para abrir");
		add("hint-choose", "Click to choose", "Clique pour choisir", "Klicke zum Auswählen", "Klik om te kiezen", "Haz clic para elegir", "Clicca per scegliere", "Clique para escolher");
		add("hint-change", "Click to change it", "Clique pour le changer", "Klicke zum Ändern", "Klik om te wijzigen", "Haz clic para cambiarlo", "Clicca per cambiarlo", "Clique para mudar");
		add("hint-type", "Left click: write it in the chat", "Clic gauche : l'écrire dans le chat", "Linksklick: im Chat schreiben", "Linkerklik: typ het in de chat", "Clic izquierdo: escribirlo en el chat", "Clic sinistro: scrivilo in chat", "Clique esquerdo: escrever no chat");
		add("hint-clear", "Right click: remove it", "Clic droit : l'enlever", "Rechtsklick: entfernen", "Rechterklik: verwijderen", "Clic derecho: quitarlo", "Clic destro: toglilo", "Clique direito: remover");
		add("hint-toggle", "Click: yes or no", "Clique : oui ou non", "Klick: ja oder nein", "Klik: ja of nee", "Clic: sí o no", "Clic: sì o no", "Clique: sim ou não");
		add("hint-number", "Left click: more, right click: less (shift: faster)", "Clic gauche : plus, clic droit : moins (shift : plus vite)", "Linksklick: mehr, Rechtsklick: weniger (Shift: schneller)", "Linkerklik: meer, rechterklik: minder (shift: sneller)", "Clic izquierdo: más, clic derecho: menos (shift: más rápido)", "Clic sinistro: più, clic destro: meno (shift: più veloce)", "Clique esquerdo: mais, clique direito: menos (shift: mais rápido)");
		add("hint-material", "Click an item of your inventory to use it", "Clique un objet de ton inventaire pour l'utiliser", "Klicke ein Item in deinem Inventar an, um es zu nutzen", "Klik een item in je inventaris om het te gebruiken", "Haz clic en un objeto de tu inventario para usarlo", "Clicca un oggetto del tuo inventario per usarlo", "Clique num item do seu inventário para usá-lo");
		add("hint-edit", "Left click: change it", "Clic gauche : le modifier", "Linksklick: ändern", "Linkerklik: wijzigen", "Clic izquierdo: modificarlo", "Clic sinistro: modificalo", "Clique esquerdo: mudar");
		add("hint-remove", "Right click: remove it", "Clic droit : l'enlever", "Rechtsklick: entfernen", "Rechterklik: verwijderen", "Clic derecho: quitarlo", "Clic destro: toglilo", "Clique direito: remover");
		add("hint-up", "Shift + left click: one line up", "Shift + clic gauche : une ligne plus haut", "Shift + Linksklick: eine Zeile höher", "Shift + linkerklik: één regel omhoog", "Shift + clic izquierdo: una línea arriba", "Shift + clic sinistro: una riga in su", "Shift + clique esquerdo: uma linha acima");
		add("hint-down", "Shift + right click: one line down", "Shift + clic droit : une ligne plus bas", "Shift + Rechtsklick: eine Zeile tiefer", "Shift + rechterklik: één regel omlaag", "Shift + clic derecho: una línea abajo", "Shift + clic destro: una riga in giù", "Shift + clique direito: uma linha abaixo");
		add("hint-move", "Right click: move it", "Clic droit : le déplacer", "Rechtsklick: verschieben", "Rechterklik: verplaatsen", "Clic derecho: moverlo", "Clic destro: spostalo", "Clique direito: mover");
		add("hint-copy", "Shift + left click: copy it", "Shift + clic gauche : le copier", "Shift + Linksklick: kopieren", "Shift + linkerklik: kopiëren", "Shift + clic izquierdo: copiarlo", "Shift + clic sinistro: copialo", "Shift + clique esquerdo: copiar");
		add("hint-place-swap", "Click: put it here", "Clique : le mettre ici", "Klick: hierhin", "Klik: zet het hier", "Clic: ponerlo aquí", "Clic: mettilo qui", "Clique: colocar aqui");
		add("hint-delete", "Click, then click again", "Clique, puis clique encore", "Klicke, dann noch einmal", "Klik, en klik nog eens", "Haz clic, y otra vez", "Clicca, poi clicca ancora", "Clique, e clique de novo");

		// An item
		add("material", "&fMaterial", "&fMatériau", "&fMaterial", "&fMateriaal", "&fMaterial", "&fMateriale", "&fMaterial");
		add("name", "&fName", "&fNom", "&fName", "&fNaam", "&fNombre", "&fNome", "&fNome");
		add("lore", "&fLore", "&fDescription", "&fBeschreibung", "&fBeschrijving", "&fDescripción", "&fDescrizione", "&fDescrição");
		add("amount", "&fAmount", "&fQuantité", "&fAnzahl", "&fAantal", "&fCantidad", "&fQuantità", "&fQuantidade");
		add("glow", "&fGlow", "&fBrillance", "&fLeuchten", "&fGloed", "&fBrillo", "&fBagliore", "&fBrilho");
		add("model", "&fItem model (1.21.4+)", "&fModèle d'objet (1.21.4+)", "&fItem-Modell (1.21.4+)", "&fItem-model (1.21.4+)", "&fModelo de objeto (1.21.4+)", "&fModello dell'oggetto (1.21.4+)", "&fModelo do item (1.21.4+)");
		add("model-data", "&fCustom model data", "&fCustom model data", "&fCustom Model Data", "&fCustom model data", "&fCustom model data", "&fCustom model data", "&fCustom model data");
		add("actions", "&fActions of a click", "&fActions d'un clic", "&fAktionen beim Klick", "&fActies bij een klik", "&fAcciones de un clic", "&fAzioni di un clic", "&fAções de um clique");
		add("clicks", "&fActions of one kind of click", "&fActions par type de clic", "&fAktionen je Klickart", "&fActies per soort klik", "&fAcciones por tipo de clic", "&fAzioni per tipo di clic", "&fAções por tipo de clique");
		add("view", "&fConditions to see it", "&fConditions pour le voir", "&fBedingungen zum Sehen", "&fVoorwaarden om te zien", "&fCondiciones para verlo", "&fCondizioni per vederlo", "&fCondições para ver");
		add("requirements", "&fConditions to click it", "&fConditions pour cliquer", "&fBedingungen zum Klicken", "&fVoorwaarden om te klikken", "&fCondiciones para hacer clic", "&fCondizioni per cliccare", "&fCondições para clicar");
		add("deny", "&fActions when the click is refused", "&fActions si le clic est refusé", "&fAktionen bei verweigertem Klick", "&fActies bij een geweigerde klik", "&fAcciones si se rechaza el clic", "&fAzioni se il clic è rifiutato", "&fAções se o clique for recusado");
		add("update", "&fUpdated while the menu is open", "&fMis à jour pendant que le menu est ouvert", "&fAktualisiert, solange das Menü offen ist", "&fBijgewerkt zolang het menu open is", "&fSe actualiza con el menú abierto", "&fAggiornato mentre il menu è aperto", "&fAtualizado com o menu aberto");
		add("priority", "&fPriority", "&fPriorité", "&fPriorität", "&fPrioriteit", "&fPrioridad", "&fPriorità", "&fPrioridade");
		add("priority-what", "The smallest number is seen first", "Le plus petit nombre passe d'abord", "Die kleinste Zahl kommt zuerst", "Het kleinste getal gaat voor", "El número menor va primero", "Il numero più piccolo va prima", "O menor número vem primeiro");
		add("worlds", "&fWorlds", "&fMondes", "&fWelten", "&fWerelden", "&fMundos", "&fMondi", "&fMundos");
		add("worlds-none", "&7None chosen: no limit", "&7Aucun choisi : pas de limite", "&7Keine gewählt: keine Grenze", "&7Geen gekozen: geen limiet", "&7Ninguno elegido: sin límite", "&7Nessuno scelto: nessun limite", "&7Nenhum escolhido: sem limite");
		add("worlds-general", "the worlds of all the join items", "les mondes de tous les objets de join", "die Welten aller Join-Items", "de werelden van alle join-items", "los mundos de todos los objetos de entrada", "i mondi di tutti gli oggetti di ingresso", "os mundos de todos os itens de entrada");
		add("colour", "&fLeather colour (red,green,blue)", "&fCouleur du cuir (rouge,vert,bleu)", "&fLederfarbe (rot,grün,blau)", "&fLeerkleur (rood,groen,blauw)", "&fColor del cuero (rojo,verde,azul)", "&fColore del cuoio (rosso,verde,blu)", "&fCor do couro (vermelho,verde,azul)");
		add("special", "&fSpecial item", "&fObjet spécial", "&fSpezial-Item", "&fSpeciaal item", "&fObjeto especial", "&fOggetto speciale", "&fItem especial");
		add("enabled", "&fEnabled", "&fActivé", "&fAktiviert", "&fIngeschakeld", "&fActivado", "&fAttivo", "&fAtivado");
		add("offhand", "&fSecond hand", "&fSeconde main", "&fZweithand", "&fTweede hand", "&fSegunda mano", "&fSeconda mano", "&fSegunda mão");
		add("delete", "&cDelete this item", "&cSupprimer cet objet", "&cDieses Item löschen", "&cDit item verwijderen", "&cEliminar este objeto", "&cElimina questo oggetto", "&cApagar este item");
		add("delete-sure", "&4Click again to delete", "&4Clique encore pour supprimer", "&4Noch einmal klicken zum Löschen", "&4Klik nog eens om te verwijderen", "&4Haz clic otra vez para eliminar", "&4Clicca ancora per eliminare", "&4Clique de novo para apagar");
		add("delete-copy", "&7A copy stays in StockageInfo/Backups", "&7Une copie reste dans StockageInfo/Backups", "&7Eine Kopie bleibt in StockageInfo/Backups", "&7Een kopie blijft in StockageInfo/Backups", "&7Queda una copia en StockageInfo/Backups", "&7Una copia resta in StockageInfo/Backups", "&7Uma cópia fica em StockageInfo/Backups");

		// A menu
		add("items", "&aItems of the menu", "&aObjets du menu", "&aItems des Menüs", "&aItems van het menu", "&aObjetos del menú", "&aOggetti del menu", "&aItens do menu");
		add("options", "&eOptions of the menu", "&eRéglages du menu", "&eEinstellungen des Menüs", "&eOpties van het menu", "&eOpciones del menú", "&eOpzioni del menu", "&eOpções do menu");
		add("title", "&fTitle", "&fTitre", "&fTitel", "&fTitel", "&fTítulo", "&fTitolo", "&fTítulo");
		add("rows", "&fRows", "&fLignes", "&fReihen", "&fRijen", "&fFilas", "&fRighe", "&fLinhas");
		add("shape", "&fShown as", "&fAffiché comme", "&fAngezeigt als", "&fGetoond als", "&fSe muestra como", "&fMostrato come", "&fMostrado como");
		add("shape-chest", "a chest", "un coffre", "eine Truhe", "een kist", "un cofre", "una cassa", "um baú");
		add("shape-dialog", "a dialog of the game (1.21.6+), a chest for the older ones", "un dialogue du jeu (1.21.6+), un coffre pour les plus anciens", "ein Dialog des Spiels (1.21.6+), eine Truhe für ältere", "een dialoog van het spel (1.21.6+), een kist voor oudere", "un diálogo del juego (1.21.6+), un cofre para los anteriores", "un dialogo del gioco (1.21.6+), una cassa per i precedenti", "um diálogo do jogo (1.21.6+), um baú para os anteriores");
		add("window-text", "&fText of the dialog", "&fTexte du dialogue", "&fText des Dialogs", "&fTekst van de dialoog", "&fTexto del diálogo", "&fTesto del dialogo", "&fTexto do diálogo");
		add("columns", "&fColumns", "&fColonnes", "&fSpalten", "&fKolommen", "&fColumnas", "&fColonne", "&fColunas");
		add("columns-what", "Buttons side by side in the dialog, 1 to 10", "Boutons côte à côte dans le dialogue, de 1 à 10", "Knöpfe nebeneinander im Dialog, 1 bis 10", "Knoppen naast elkaar in de dialoog, 1 tot 10", "Botones uno al lado del otro en el diálogo, de 1 a 10", "Pulsanti affiancati nel dialogo, da 1 a 10", "Botões lado a lado no diálogo, de 1 a 10");
		add("fill", "&fItem of the empty slots", "&fObjet des cases vides", "&fItem der leeren Plätze", "&fItem van de lege vakken", "&fObjeto de las casillas vacías", "&fOggetto degli slot vuoti", "&fItem dos espaços vazios");
		add("commands", "&fCommands that open it", "&fCommandes qui l'ouvrent", "&fBefehle zum Öffnen", "&fCommando's om te openen", "&fComandos que lo abren", "&fComandi che lo aprono", "&fComandos que o abrem");
		add("permission", "&fPermission to open it", "&fPermission pour l'ouvrir", "&fBerechtigung zum Öffnen", "&fPermissie om te openen", "&fPermiso para abrirlo", "&fPermesso per aprirlo", "&fPermissão para abrir");
		add("open-actions", "&fActions when it opens", "&fActions à l'ouverture", "&fAktionen beim Öffnen", "&fActies bij het openen", "&fAcciones al abrirse", "&fAzioni all'apertura", "&fAções ao abrir");
		add("close-actions", "&fActions when it closes", "&fActions à la fermeture", "&fAktionen beim Schließen", "&fActies bij het sluiten", "&fAcciones al cerrarse", "&fAzioni alla chiusura", "&fAções ao fechar");
		add("refresh", "&fRefresh", "&fActualisation", "&fAktualisierung", "&fVerversing", "&fActualización", "&fAggiornamento", "&fAtualização");
		add("refresh-what", "In ticks (20 = one second), 0: never", "En ticks (20 = une seconde), 0 : jamais", "In Ticks (20 = eine Sekunde), 0: nie", "In ticks (20 = één seconde), 0: nooit", "En ticks (20 = un segundo), 0: nunca", "In tick (20 = un secondo), 0: mai", "Em ticks (20 = um segundo), 0: nunca");
		add("preview", "&bSee it as a player", "&bLe voir comme un joueur", "&bAls Spieler ansehen", "&bBekijk het als speler", "&bVerlo como un jugador", "&bVedilo come un giocatore", "&bVer como jogador");
		add("delete-menu", "&cDelete this menu", "&cSupprimer ce menu", "&cDieses Menü löschen", "&cDit menu verwijderen", "&cEliminar este menú", "&cElimina questo menu", "&cApagar este menu");
		add("new-menu", "&aNew menu", "&aNouveau menu", "&aNeues Menü", "&aNieuw menu", "&aNuevo menú", "&aNuovo menu", "&aNovo menu");
		add("new-item", "&aNew item", "&aNouvel objet", "&aNeues Item", "&aNieuw item", "&aNuevo objeto", "&aNuovo oggetto", "&aNovo item");
		add("new-item-how", "Click an item of your inventory, or click here to write its name", "Clique un objet de ton inventaire, ou clique ici pour écrire son nom", "Klicke ein Item in deinem Inventar an, oder hier, um seinen Namen zu schreiben", "Klik een item in je inventaris, of klik hier om de naam te typen", "Haz clic en un objeto de tu inventario, o aquí para escribir su nombre", "Clicca un oggetto del tuo inventario, o qui per scrivere il suo nome", "Clique num item do seu inventário, ou aqui para escrever o nome");
		add("help", "&eHow it works", "&eComment ça marche", "&eSo funktioniert es", "&eHoe het werkt", "&eCómo funciona", "&eCome funziona", "&eComo funciona");
		add("help-1", "&7Left click an item to change it, right click to move it", "&7Clic gauche sur un objet pour le modifier, clic droit pour le déplacer", "&7Linksklick auf ein Item zum Ändern, Rechtsklick zum Verschieben", "&7Linkerklik op een item om te wijzigen, rechterklik om te verplaatsen", "&7Clic izquierdo en un objeto para modificarlo, derecho para moverlo", "&7Clic sinistro su un oggetto per modificarlo, destro per spostarlo", "&7Clique esquerdo num item para mudar, direito para mover");
		add("help-2", "&7Click an item of your inventory to add it", "&7Clique un objet de ton inventaire pour l'ajouter", "&7Klicke ein Item in deinem Inventar an, um es hinzuzufügen", "&7Klik een item in je inventaris om het toe te voegen", "&7Haz clic en un objeto de tu inventario para añadirlo", "&7Clicca un oggetto del tuo inventario per aggiungerlo", "&7Clique num item do seu inventário para adicionar");
		add("help-3", "&7Click beside the window for the options", "&7Clique à côté de la fenêtre pour les réglages", "&7Klicke neben das Fenster für die Einstellungen", "&7Klik naast het venster voor de opties", "&7Haz clic fuera de la ventana para las opciones", "&7Clicca fuori dalla finestra per le opzioni", "&7Clique fora da janela para as opções");
		add("help-4", "&7Everything is saved at once, with a copy of the file", "&7Tout est enregistré aussitôt, avec une copie du fichier", "&7Alles wird sofort gespeichert, mit einer Kopie der Datei", "&7Alles wordt meteen opgeslagen, met een kopie van het bestand", "&7Todo se guarda al momento, con una copia del archivo", "&7Tutto è salvato subito, con una copia del file", "&7Tudo é salvo na hora, com uma cópia do arquivo");

		// The actions
		add("action-menu", "&fOpen a menu", "&fOuvrir un menu", "&fEin Menü öffnen", "&fEen menu openen", "&fAbrir un menú", "&fAprire un menu", "&fAbrir um menu");
		add("action-bungee", "&fSend to a server", "&fEnvoyer sur un serveur", "&fAuf einen Server senden", "&fNaar een server sturen", "&fEnviar a un servidor", "&fMandare a un server", "&fEnviar a um servidor");
		add("action-warp", "&fTeleport to a warp", "&fTéléporter à un warp", "&fZu einem Warp teleportieren", "&fNaar een warp teleporteren", "&fTeletransportar a un warp", "&fTeletrasportare a un warp", "&fTeleportar a um warp");
		add("action-spawn", "&fTeleport to a spawn", "&fTéléporter à un spawn", "&fZu einem Spawn teleportieren", "&fNaar een spawn teleporteren", "&fTeletransportar a un spawn", "&fTeletrasportare a uno spawn", "&fTeleportar a um spawn");
		add("action-command-player", "&fCommand of the player", "&fCommande du joueur", "&fBefehl des Spielers", "&fCommando van de speler", "&fComando del jugador", "&fComando del giocatore", "&fComando do jogador");
		add("action-command-console", "&fCommand of the console", "&fCommande de la console", "&fBefehl der Konsole", "&fCommando van de console", "&fComando de la consola", "&fComando della console", "&fComando do console");
		add("action-message", "&fMessage in the chat", "&fMessage dans le chat", "&fNachricht im Chat", "&fBericht in de chat", "&fMensaje en el chat", "&fMessaggio in chat", "&fMensagem no chat");
		add("action-send-title", "&fTitle", "&fTitre à l'écran", "&fTitel", "&fTitel", "&fTítulo", "&fTitolo", "&fTítulo");
		add("action-send-actionbar", "&fMessage in the action bar", "&fMessage dans la barre d'action", "&fNachricht in der Aktionsleiste", "&fBericht in de actiebalk", "&fMensaje en la barra de acción", "&fMessaggio nella barra d'azione", "&fMensagem na barra de ação");
		add("action-sounds", "&fSound", "&fSon", "&fGeräusch", "&fGeluid", "&fSonido", "&fSuono", "&fSom");
		add("action-cosmetics", "&fOpen the cosmetics", "&fOuvrir les cosmétiques", "&fCosmetics öffnen", "&fCosmetica openen", "&fAbrir los cosméticos", "&fAprire i cosmetici", "&fAbrir os cosméticos");
		add("action-music", "&fOpen the music", "&fOuvrir la musique", "&fMusik öffnen", "&fMuziek openen", "&fAbrir la música", "&fAprire la musica", "&fAbrir a música");
		add("action-rules", "&fShow the rules", "&fAfficher les règles", "&fDie Regeln zeigen", "&fDe regels tonen", "&fMostrar las reglas", "&fMostrare le regole", "&fMostrar as regras");
		add("action-back", "&fMenu of before", "&fMenu précédent", "&fVorheriges Menü", "&fVorige menu", "&fMenú anterior", "&fMenu precedente", "&fMenu anterior");
		add("action-refresh", "&fRefresh the menu", "&fActualiser le menu", "&fMenü aktualisieren", "&fMenu verversen", "&fActualizar el menú", "&fAggiornare il menu", "&fAtualizar o menu");
		add("action-close", "&fClose the menu", "&fFermer le menu", "&fMenü schließen", "&fMenu sluiten", "&fCerrar el menú", "&fChiudere il menu", "&fFechar o menu");
		add("action-other", "&fAnother action", "&fUne autre action", "&fEine andere Aktion", "&fEen andere actie", "&fOtra acción", "&fUn'altra azione", "&fOutra ação");

		// What is asked in the chat
		add("ask", "Write in the chat: &e{0}", "Écris dans le chat : &e{0}", "Schreibe in den Chat: &e{0}", "Typ in de chat: &e{0}", "Escribe en el chat: &e{0}", "Scrivi in chat: &e{0}", "Escreva no chat: &e{0}");
		add("ask-current", "&7Now (click to correct it): ", "&7Actuel (clique pour le corriger) : ", "&7Aktuell (klicke zum Korrigieren): ", "&7Nu (klik om te verbeteren): ", "&7Actual (haz clic para corregirlo): ", "&7Attuale (clicca per correggerlo): ", "&7Atual (clique para corrigir): ");
		add("ask-cancel", "&8Write &7cancel &8to change nothing", "&8Écris &7cancel &8pour ne rien changer", "&8Schreibe &7cancel&8, um nichts zu ändern", "&8Typ &7cancel &8om niets te wijzigen", "&8Escribe &7cancel &8para no cambiar nada", "&8Scrivi &7cancel &8per non cambiare nulla", "&8Escreva &7cancel &8para não mudar nada");
		add("ask-material", "a material (DIAMOND_SWORD), head:<player> or nexo:<id>", "un matériau (DIAMOND_SWORD), head:<joueur> ou nexo:<id>", "ein Material (DIAMOND_SWORD), head:<Spieler> oder nexo:<id>", "een materiaal (DIAMOND_SWORD), head:<speler> of nexo:<id>", "un material (DIAMOND_SWORD), head:<jugador> o nexo:<id>", "un materiale (DIAMOND_SWORD), head:<giocatore> o nexo:<id>", "um material (DIAMOND_SWORD), head:<jogador> ou nexo:<id>");
		add("ask-menu-name", "the name of the menu (small letters, numbers, - and _)", "le nom du menu (minuscules, chiffres, - et _)", "der Name des Menüs (Kleinbuchstaben, Zahlen, - und _)", "de naam van het menu (kleine letters, cijfers, - en _)", "el nombre del menú (minúsculas, números, - y _)", "il nome del menu (minuscole, numeri, - e _)", "o nome do menu (minúsculas, números, - e _)");
		add("ask-server", "the name of the server, as in the proxy", "le nom du serveur, comme dans le proxy", "der Name des Servers, wie im Proxy", "de naam van de server, zoals in de proxy", "el nombre del servidor, como en el proxy", "il nome del server, come nel proxy", "o nome do servidor, como no proxy");
		add("ask-warp", "the name of the warp", "le nom du warp", "der Name des Warps", "de naam van de warp", "el nombre del warp", "il nome del warp", "o nome do warp");
		add("ask-spawn", "the name of the spawn", "le nom du spawn", "der Name des Spawns", "de naam van de spawn", "el nombre del spawn", "il nome dello spawn", "o nome do spawn");
		add("ask-command", "the command, without /", "la commande, sans le /", "der Befehl, ohne /", "het commando, zonder /", "el comando, sin /", "il comando, senza /", "o comando, sem /");
		add("ask-message", "the message", "le message", "die Nachricht", "het bericht", "el mensaje", "il messaggio", "a mensagem");
		add("ask-title", "the title //n the text under it", "le titre //n le texte en dessous", "der Titel //n der Text darunter", "de titel //n de tekst eronder", "el título //n el texto de debajo", "il titolo //n il testo sotto", "o título //n o texto abaixo");
		add("ask-sound", "the sound (UI_BUTTON_CLICK)", "le son (UI_BUTTON_CLICK)", "das Geräusch (UI_BUTTON_CLICK)", "het geluid (UI_BUTTON_CLICK)", "el sonido (UI_BUTTON_CLICK)", "il suono (UI_BUTTON_CLICK)", "o som (UI_BUTTON_CLICK)");
		add("ask-action", "the action, as in the files: [xxx]: value", "l'action, comme dans les fichiers : [xxx]: valeur", "die Aktion, wie in den Dateien: [xxx]: Wert", "de actie, zoals in de bestanden: [xxx]: waarde", "la acción, como en los archivos: [xxx]: valor", "l'azione, come nei file: [xxx]: valore", "a ação, como nos arquivos: [xxx]: valor");
		add("ask-book", "the book of Book-List.yml", "le livre de Book-List.yml", "das Buch aus Book-List.yml", "het boek uit Book-List.yml", "el libro de Book-List.yml", "il libro di Book-List.yml", "o livro de Book-List.yml");

		// The messages
		add("cancelled", "Nothing was changed.", "Rien n'a été changé.", "Nichts wurde geändert.", "Er is niets gewijzigd.", "No se ha cambiado nada.", "Non è cambiato nulla.", "Nada foi mudado.");
		add("refused", "&c{0} was not changed: {1}", "&c{0} n'a pas été modifié : {1}", "&c{0} wurde nicht geändert: {1}", "&c{0} is niet gewijzigd: {1}", "&cNo se ha cambiado {0}: {1}", "&c{0} non è stato cambiato: {1}", "&c{0} não foi mudado: {1}");
		add("changed-meanwhile", "&cThis list was changed in the meantime. Here is what it says now.", "&cCette liste a été changée entre-temps. Voici ce qu'elle dit maintenant.", "&cDiese Liste wurde inzwischen geändert. So sieht sie jetzt aus.", "&cDeze lijst is intussen gewijzigd. Dit staat er nu.", "&cEsta lista ha cambiado mientras tanto. Esto es lo que dice ahora.", "&cQuesta lista è cambiata nel frattempo. Ecco cosa dice ora.", "&cEsta lista mudou nesse meio tempo. Veja o que ela diz agora.");
		add("gone", "&cThe item {0} is no longer there.", "&cL'objet {0} n'existe plus.", "&cDas Item {0} gibt es nicht mehr.", "&cHet item {0} bestaat niet meer.", "&cEl objeto {0} ya no existe.", "&cL'oggetto {0} non c'è più.", "&cO item {0} não existe mais.");
		add("deleted", "&e{0}&7 is deleted.", "&e{0}&7 est supprimé.", "&e{0}&7 ist gelöscht.", "&e{0}&7 is verwijderd.", "&e{0}&7 se ha eliminado.", "&e{0}&7 è eliminato.", "&e{0}&7 foi apagado.");
		add("no-menu", "&cThere is no menu {0}.", "&cIl n'y a pas de menu {0}.", "&cEs gibt kein Menü {0}.", "&cEr is geen menu {0}.", "&cNo hay ningún menú {0}.", "&cNon c'è nessun menu {0}.", "&cNão há menu {0}.");
		add("bad-name", "&c{0}: a name already used, or with other characters than a-z, 0-9, - and _.", "&c{0} : un nom déjà pris, ou avec d'autres caractères que a-z, 0-9, - et _.", "&c{0}: ein Name, der schon vergeben ist oder andere Zeichen als a-z, 0-9, - und _ hat.", "&c{0}: een naam die al bestaat, of met andere tekens dan a-z, 0-9, - en _.", "&c{0}: un nombre ya usado, o con otros caracteres que a-z, 0-9, - y _.", "&c{0}: un nome già usato, o con caratteri diversi da a-z, 0-9, - e _.", "&c{0}: um nome já usado, ou com caracteres além de a-z, 0-9, - e _.");
		add("not-number", "&c{0} is not a number.", "&c{0} n'est pas un nombre.", "&c{0} ist keine Zahl.", "&c{0} is geen getal.", "&c{0} no es un número.", "&c{0} non è un numero.", "&c{0} não é um número.");
		add("not-material", "&c{0} is not a material of this Minecraft.", "&c{0} n'est pas un matériau de ce Minecraft.", "&c{0} ist kein Material dieses Minecraft.", "&c{0} is geen materiaal van deze Minecraft.", "&c{0} no es un material de este Minecraft.", "&c{0} non è un materiale di questo Minecraft.", "&c{0} não é um material deste Minecraft.");
		add("items-outside", "&e{0} item(s) are now outside the menu. They stay in the file: add a row to see them again.", "&e{0} objet(s) sont maintenant hors du menu. Ils restent dans le fichier : ajoute une ligne pour les revoir.", "&e{0} Item(s) liegen jetzt außerhalb des Menüs. Sie bleiben in der Datei: eine Reihe mehr zeigt sie wieder.", "&e{0} item(s) vallen nu buiten het menu. Ze blijven in het bestand: voeg een rij toe om ze weer te zien.", "&e{0} objeto(s) quedan ahora fuera del menú. Siguen en el archivo: añade una fila para verlos.", "&e{0} oggetto/i sono ora fuori dal menu. Restano nel file: aggiungi una riga per rivederli.", "&e{0} item(ns) estão agora fora do menu. Eles ficam no arquivo: adicione uma linha para vê-los.");
		add("six-rows", "This menu has six rows: click beside the window for its options.", "Ce menu a six lignes : clique à côté de la fenêtre pour ses réglages.", "Dieses Menü hat sechs Reihen: klicke neben das Fenster für seine Einstellungen.", "Dit menu heeft zes rijen: klik naast het venster voor de opties.", "Este menú tiene seis filas: haz clic fuera de la ventana para sus opciones.", "Questo menu ha sei righe: clicca fuori dalla finestra per le opzioni.", "Este menu tem seis linhas: clique fora da janela para as opções.");
		add("title-taken", "&8This slot is taken", "&8Cette case est prise", "&8Dieser Platz ist belegt", "&8Dit vak is bezet", "&8Esta casilla está ocupada", "&8Questo slot è occupato", "&8Este espaço está ocupado");
		add("replace", "&cReplace", "&cRemplacer", "&cErsetzen", "&cVervangen", "&cReemplazar", "&cSostituisci", "&cSubstituir");
		add("replace-what", "The new item takes the slot, the old one is removed from it", "Le nouvel objet prend la case, l'ancien en est retiré", "Das neue Item kommt auf den Platz, das alte wird dort entfernt", "Het nieuwe item neemt het vak, het oude wordt er weggehaald", "El objeto nuevo ocupa la casilla, el antiguo se quita de ella", "Il nuovo oggetto prende lo slot, il vecchio viene tolto", "O novo item ocupa o espaço, o antigo é retirado dele");
		add("share", "&aShare the slot", "&aPartager la case", "&aPlatz teilen", "&aVak delen", "&aCompartir la casilla", "&aCondividi lo slot", "&aPartilhar o espaço");
		add("share-what", "Both stay, but a player sees only one: give them different conditions or worlds", "Les deux restent, mais un joueur n'en voit qu'un : donne-leur des conditions ou des mondes différents", "Beide bleiben, aber ein Spieler sieht nur eines: gib ihnen verschiedene Bedingungen oder Welten", "Beide blijven, maar een speler ziet er maar één: geef ze andere voorwaarden of werelden", "Los dos se quedan, pero un jugador solo ve uno: dales condiciones o mundos distintos", "Restano entrambi, ma un giocatore ne vede uno solo: dai loro condizioni o mondi diversi", "Os dois ficam, mas um jogador só vê um: dê condições ou mundos diferentes a eles");
		add("other-slot", "&eAnother slot", "&eUne autre case", "&eEin anderer Platz", "&eEen ander vak", "&eOtra casilla", "&eUn altro slot", "&eOutro espaço");
		add("menu-full", "&eEvery slot is taken. Add a row in the options (click beside the window), or click a slot to replace or share it.", "&eToutes les cases sont prises. Ajoute une ligne dans les réglages (clique à côté de la fenêtre), ou clique une case pour la remplacer ou la partager.", "&eAlle Plätze sind belegt. Füge in den Einstellungen eine Reihe hinzu (klicke neben das Fenster), oder klicke einen Platz, um ihn zu ersetzen oder zu teilen.", "&eAlle vakken zijn bezet. Voeg een rij toe in de opties (klik naast het venster), of klik een vak om het te vervangen of te delen.", "&eTodas las casillas están ocupadas. Añade una fila en las opciones (haz clic fuera de la ventana), o haz clic en una casilla para reemplazarla o compartirla.", "&eTutti gli slot sono occupati. Aggiungi una riga nelle opzioni (clicca fuori dalla finestra), o clicca uno slot per sostituirlo o condividerlo.", "&eTodos os espaços estão ocupados. Adicione uma linha nas opções (clique fora da janela), ou clique num espaço para o substituir ou partilhar.");
		add("menu-full-max", "&eEvery slot is taken, and this menu can't be bigger. Click a slot to replace or share it, or make a second menu, opened by the action [menu].", "&eToutes les cases sont prises, et ce menu ne peut pas être plus grand. Clique une case pour la remplacer ou la partager, ou fais un deuxième menu, ouvert par l'action [menu].", "&eAlle Plätze sind belegt, und dieses Menü kann nicht größer werden. Klicke einen Platz, um ihn zu ersetzen oder zu teilen, oder mache ein zweites Menü, geöffnet mit der Aktion [menu].", "&eAlle vakken zijn bezet, en dit menu kan niet groter. Klik een vak om het te vervangen of te delen, of maak een tweede menu, geopend met de actie [menu].", "&eTodas las casillas están ocupadas y este menú no puede ser más grande. Haz clic en una casilla para reemplazarla o compartirla, o crea un segundo menú, abierto con la acción [menu].", "&eTutti gli slot sono occupati e questo menu non può essere più grande. Clicca uno slot per sostituirlo o condividerlo, o crea un secondo menu, aperto con l'azione [menu].", "&eTodos os espaços estão ocupados e este menu não pode ser maior. Clique num espaço para o substituir ou partilhar, ou crie um segundo menu, aberto pela ação [menu].");
	}
}
