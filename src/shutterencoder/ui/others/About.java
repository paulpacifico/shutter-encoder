/*******************************************************************************************
* Copyright (C) 2026 StreamTek (StreamTek Encoder, based on Shutter Encoder by PACIFICO PAUL)
*
* This program is free software; you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation; either version 2 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License along
* with this program; if not, write to the Free Software Foundation, Inc.,
* 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
* 
********************************************************************************************/

package shutterencoder.ui.others;

import java.awt.Desktop;
import java.awt.Image;
import java.net.URI;

import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import shutterencoder.ui.main.Main;

//StreamTek: "Sobre" com os créditos do Shutter Encoder, a licença (GPL-3.0) e o código-fonte deste fork (GPL-3.0, seção 5)
public class About {

	public static final String SOURCE_URL = "https://github.com/alecshoppe/streamtek-encoder";
	public static final String ORIGINAL_URL = "https://www.shutterencoder.com";
	public static final String LICENSE_URL = "https://www.gnu.org/licenses/gpl-3.0.html";

	//texto do idioma escolhido; sem a chave (idiomas sem tradução), o inglês
	private static String text(String key, String english) {
		return Main.language.getProperty(key, english);
	}

	public static void show() {

		Image logo = new ImageIcon(About.class.getClassLoader().getResource("resources/icon.png")).getImage();
		ImageIcon icon = new ImageIcon(logo.getScaledInstance(64, 64, Image.SCALE_SMOOTH));

		String message = "<html><b>StreamTek Encoder " + Main.streamtekVersion + "</b><br><br>"
				+ text("aboutBasedOn", "Based on Shutter Encoder") + " " + Main.actualVersion + ", "
				+ text("aboutAuthor", "by Paul Pacifico") + ".<br>"
				+ text("aboutModified", "Modified by StreamTek (December 2026).") + "<br><br>"
				+ text("aboutLicense", "Free software under the GNU General Public License: you can use, study, share and modify it.") + "<br>"
				+ text("aboutWarranty", "It comes with no warranty.") + "<br><br>"
				+ text("aboutSource", "Source code") + ": " + SOURCE_URL + "</html>";

		String[] options = { text("aboutOpenSource", "Source code"), text("aboutOriginal", "Shutter Encoder (original)"), "OK" };

		int choice = JOptionPane.showOptionDialog(Main.frame, message, "StreamTek Encoder", JOptionPane.DEFAULT_OPTION,
				JOptionPane.PLAIN_MESSAGE, icon, options, options[2]);

		try {
			if (choice == 0)
				Desktop.getDesktop().browse(new URI(SOURCE_URL));
			else if (choice == 1)
				Desktop.getDesktop().browse(new URI(ORIGINAL_URL));
		} catch (Exception e) {
			System.out.println(e);
		}
	}
}
