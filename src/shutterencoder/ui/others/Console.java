/*******************************************************************************************
* Copyright (C) 2027 PACIFICO PAUL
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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Document;
import javax.swing.text.Highlighter;

import com.formdev.flatlaf.util.SystemFileChooser;

import shutterencoder.ui.main.Main;
import shutterencoder.utils.Utils;

@SuppressWarnings("serial")
public class Console extends JFrame {

	public static JFrame frmConsole;
	public static Rectangle savedBounds;
	public static JTextArea consoleFFMPEG = new JTextArea();
	public static JTextArea consoleFFPROBE = new JTextArea();
	public static JTextArea consoleBMXTRANSWRAP = new JTextArea();	
	public static JTextArea consoleDVDAUTHOR = new JTextArea();
	public static JTextArea consoleTSMUXER =  new JTextArea();
	public static JTextArea consoleMEDIAINFO = new JTextArea();
	public static JTextArea consoleYOUTUBEDL = new JTextArea();
	public static JTextArea consoleDCRAW = new JTextArea();
	public static JTextArea consoleEXIFTOOL = new JTextArea();	
	public static JTextArea consoleXPDFREADER = new JTextArea();
	public static JTextArea consoleNCNN = new JTextArea();
	public static JTextArea consolePYTHON = new JTextArea();
	public static JTabbedPane tabbedPane;
	private JScrollPane scrollFFMPEG;
	private JScrollPane scrollFFPROBE;
	private JScrollPane scrollBMXTRANSWRAP;
	private JScrollPane scrollDVDAUTHOR;
	private JScrollPane scrollTSMUXER;
	private JScrollPane scrollMEDIAINFO;
	private JScrollPane scrollYOUTUBEDL;
	private JScrollPane scrollDCRAW;
	private JScrollPane scrollEXIFTOOL;
	private JScrollPane scrollXPDFREADER;
	private JScrollPane scrollNCNN;
	private JScrollPane scrollPYTHON;
	
	private JMenuBar menuBar;
	private final JSpinner spinner;
	private JCheckBoxMenuItem followLine;
	
	// Search box
	private JTextField searchField;
	private JLabel searchCount;
	private final List<Object> searchTags = new ArrayList<>();
	private JTextArea searchedArea;
	private int searchStart = 0;

	public Console() {	
		
		frmConsole = new JFrame();
		frmConsole.setTitle("Console");
		
		if (System.getProperty("os.name").contains("Mac") == false)
			frmConsole.setIconImage(new ImageIcon(getClass().getClassLoader().getResource("resources/icon.png")).getImage());
		
		frmConsole.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frmConsole.getContentPane().setLayout(new BorderLayout());

		if (savedBounds != null)
		{
			frmConsole.setBounds(savedBounds.getBounds());
		}
		else
		{
			frmConsole.setSize(1200, 800);
			frmConsole.setLocation(Main.frame.getX() + (Main.frame.getWidth() - frmConsole.getWidth()) / 2, Main.frame.getY() + (Main.frame.getHeight() - frmConsole.getHeight()) / 2);
		}
		
		System.setProperty("apple.laf.useScreenMenuBar", "false");
		
		JMenu menu = new JMenu("Console");
		menu.setLayout(null);
		menu.setFont(new Font(Main.boldFont, Font.PLAIN, 12));
		menu.setMnemonic(KeyEvent.VK_ALT);

		menuBar = new JMenuBar();
		menuBar.setLayout(new BoxLayout(menuBar, BoxLayout.X_AXIS));
		menuBar.add(menu);
		
		JMenuItem clear = new JMenuItem(Main.language.getProperty("btnEmptyList"), KeyEvent.VK_V);
		clear.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent e) {				
				switch (tabbedPane.getSelectedIndex())
				{
					case 0:
						consoleFFMPEG.setText("");
						break;
					case 1:
						consoleFFPROBE.setText("");
						break;
					case 2:
						consoleBMXTRANSWRAP.setText("");
						break;
					case 3:
						consoleDVDAUTHOR.setText("");
						break;
					case 4: 
						consoleTSMUXER.setText("");
						break;
					case 5:
						consoleMEDIAINFO.setText("");
						break;
					case 6:
						consoleYOUTUBEDL.setText("");
						break;
					case 7:
						consoleDCRAW.setText("");
						break;
					case 8:
						consoleEXIFTOOL.setText("");
						break;
					case 9:
						consoleXPDFREADER.setText("");
						break;
					case 10:
						consoleNCNN.setText("");
						break;
					case 11:
						consolePYTHON.setText("");
						break;						
				}
			}
			
		});
		
		JMenuItem save = new JMenuItem(Main.language.getProperty("btnSave"), KeyEvent.VK_S);
		save.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent e) {
				
				SystemFileChooser fc = new SystemFileChooser();
				fc.setCurrentDirectory(new File(System.getProperty("user.home") + "/Desktop"));
				fc.setSelectedFile(new File(tabbedPane.getTitleAt(tabbedPane.getSelectedIndex())));
				
				if (fc.showSaveDialog(Main.frame) == SystemFileChooser.APPROVE_OPTION)
				{
					try {
						PrintWriter writer = new PrintWriter(fc.getSelectedFile().toString().replace(".txt", "") + ".txt", "UTF-8");
							switch (tabbedPane.getSelectedIndex())
							{
								case 0:
									writer.write(consoleFFMPEG.getText());
									break;
								case 1:
									writer.write(consoleFFPROBE.getText());
									break;
								case 2:
									writer.write(consoleBMXTRANSWRAP.getText());
									break;
								case 3:
									writer.write(consoleDVDAUTHOR.getText());
									break;
								case 4: 
									writer.write(consoleTSMUXER.getText());
									break;
								case 5:
									writer.write(consoleMEDIAINFO.getText());
									break;
								case 6:
									writer.write(consoleYOUTUBEDL.getText());
									break;
								case 7:
									writer.write(consoleDCRAW.getText());
									break;
								case 8:
									writer.write(consoleEXIFTOOL.getText());
									break;
								case 9:
									writer.write(consoleXPDFREADER.getText());
									break;
								case 10:
									writer.write(consoleNCNN.getText());
									break;
								case 11:
									writer.write(consolePYTHON.getText());
									break;
							}
						writer.close();
					} catch (FileNotFoundException | UnsupportedEncodingException er) {}
				 }
			}
			
		});
		
		followLine = new JCheckBoxMenuItem(Main.language.getProperty("followLine"));	
		followLine.setSelected(true);
		menu.add(clear);
		menu.add(save);
		menu.add(followLine);								

		frmConsole.setJMenuBar(menuBar);
		
		spinner = new JSpinner( new SpinnerNumberModel(12, 1 , 100 ,1));	
		spinner.setFont(new Font(Main.boldFont, Font.PLAIN, 12));				
		spinner.setPreferredSize(new Dimension(55, spinner.getPreferredSize().height));
		spinner.setMaximumSize(spinner.getPreferredSize());
		menuBar.add(spinner);
		
		consoleAll();
		addSearchBox();
				
		frmConsole.setVisible(true);
		
	}
	
	private void addFollowLineListener(JScrollPane scrollPane) {
		
	    JScrollBar bar = scrollPane.getVerticalScrollBar();
	    final int[] lastMax = { bar.getMaximum() };

	    bar.addAdjustmentListener(new AdjustmentListener() {
	        public void adjustmentValueChanged(AdjustmentEvent e) {
	            JScrollBar adj = (JScrollBar) e.getAdjustable();
	            int max = adj.getMaximum();
	            boolean atBottom = adj.getValue() + adj.getVisibleAmount() >= max;

	            if (max > lastMax[0]) {
	                if (followLine.isSelected()) {
	                    adj.setValue(max);
	                }
	            } else {
	                followLine.setSelected(atBottom);
	            }
	            lastMax[0] = max;
	        }
	    });
	}

	private void consoleAll() {
		
		KeyListener kl = new KeyAdapter() {

			@Override
			public void keyPressed(KeyEvent e) {
				
				if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
				{
					followLine.setSelected(false);
				}
				else if (e.getKeyCode() == KeyEvent.VK_F1)
				{
					if (followLine.isSelected())
					{
						followLine.setSelected(false);
					}
					else
						followLine.setSelected(true);
				}
			}			
		};
		
		spinner.addChangeListener(new ChangeListener(){

			@Override
			public void stateChanged(ChangeEvent e) {
				consoleFFMPEG.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
				consoleFFPROBE.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));	
				consoleBMXTRANSWRAP.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));	
				consoleDVDAUTHOR.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));	
				consoleTSMUXER.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));	
				consoleMEDIAINFO.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));	
				consoleYOUTUBEDL.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
				consoleDCRAW.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
				consoleEXIFTOOL.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
				consoleXPDFREADER.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
				consoleNCNN.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
				consolePYTHON.setFont(new Font(Main.mainFont, Font.PLAIN, (int) spinner.getValue()));
			}
			
		});
		
		consoleFFMPEG.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleFFMPEG.setBackground(Utils.c30);
		consoleFFMPEG.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleFFMPEG.setWrapStyleWord(true);
		consoleFFMPEG.addKeyListener(kl);
		consoleFFPROBE.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleFFPROBE.setBackground(Utils.c30);
		consoleFFPROBE.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleFFPROBE.setWrapStyleWord(true);
		consoleFFPROBE.addKeyListener(kl);
		consoleBMXTRANSWRAP.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleBMXTRANSWRAP.setBackground(Utils.c30);
		consoleBMXTRANSWRAP.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleBMXTRANSWRAP.setWrapStyleWord(true);
		consoleBMXTRANSWRAP.addKeyListener(kl);
		consoleDVDAUTHOR.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleDVDAUTHOR.setBackground(Utils.c30);
		consoleDVDAUTHOR.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleDVDAUTHOR.setWrapStyleWord(true);
		consoleDVDAUTHOR.addKeyListener(kl);
		consoleTSMUXER.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleTSMUXER.setBackground(Utils.c30);
		consoleTSMUXER.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleTSMUXER.setWrapStyleWord(true);
		consoleTSMUXER.addKeyListener(kl);
		consoleMEDIAINFO.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleMEDIAINFO.setBackground(Utils.c30);
		consoleMEDIAINFO.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleMEDIAINFO.setWrapStyleWord(true);
		consoleMEDIAINFO.addKeyListener(kl);
		consoleYOUTUBEDL.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleYOUTUBEDL.setBackground(Utils.c30);
		consoleYOUTUBEDL.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleYOUTUBEDL.setWrapStyleWord(true);
		consoleYOUTUBEDL.addKeyListener(kl);		
		consoleDCRAW.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleDCRAW.setBackground(Utils.c30);
		consoleDCRAW.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleDCRAW.setWrapStyleWord(true);
		consoleDCRAW.addKeyListener(kl);		
		consoleEXIFTOOL.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleEXIFTOOL.setBackground(Utils.c30);
		consoleEXIFTOOL.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleEXIFTOOL.setWrapStyleWord(true);
		consoleEXIFTOOL.addKeyListener(kl);
		consoleXPDFREADER.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleXPDFREADER.setBackground(Utils.c30);
		consoleXPDFREADER.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleXPDFREADER.setWrapStyleWord(true);
		consoleXPDFREADER.addKeyListener(kl);
		consoleNCNN.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consoleNCNN.setBackground(Utils.c30);
		consoleNCNN.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consoleNCNN.setWrapStyleWord(true);
		consoleNCNN.addKeyListener(kl);
		consolePYTHON.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		consolePYTHON.setBackground(Utils.c30);
		consolePYTHON.setBounds(0, 0, frmConsole.getContentPane().getSize().width, frmConsole.getContentPane().getSize().height);
		consolePYTHON.setWrapStyleWord(true);
		consolePYTHON.addKeyListener(kl);

		scrollFFMPEG = new JScrollPane();	
		scrollFFMPEG.getViewport().add(consoleFFMPEG);
		
		scrollFFPROBE = new JScrollPane();	
		scrollFFPROBE.getViewport().add(consoleFFPROBE);
		
		scrollBMXTRANSWRAP = new JScrollPane();	
		scrollBMXTRANSWRAP.getViewport().add(consoleBMXTRANSWRAP);
		
		scrollDVDAUTHOR = new JScrollPane();	
		scrollDVDAUTHOR.getViewport().add(consoleDVDAUTHOR);
		
		scrollTSMUXER = new JScrollPane();	
		scrollTSMUXER.getViewport().add(consoleTSMUXER);
		
		scrollMEDIAINFO = new JScrollPane();	
		scrollMEDIAINFO.getViewport().add(consoleMEDIAINFO);
		
		scrollYOUTUBEDL = new JScrollPane();	
		scrollYOUTUBEDL.getViewport().add(consoleYOUTUBEDL);
		
		scrollDCRAW = new JScrollPane();	
		scrollDCRAW.getViewport().add(consoleDCRAW); 
		
		scrollEXIFTOOL = new JScrollPane();	
		scrollEXIFTOOL.getViewport().add(consoleEXIFTOOL); 

		scrollXPDFREADER = new JScrollPane();	
		scrollXPDFREADER.getViewport().add(consoleXPDFREADER); 
		
		scrollNCNN = new JScrollPane();	
		scrollNCNN.getViewport().add(consoleNCNN); 
		
		scrollPYTHON = new JScrollPane();	
		scrollPYTHON.getViewport().add(consolePYTHON); 
		
		addFollowLineListener(scrollFFMPEG);
		addFollowLineListener(scrollFFPROBE);
		addFollowLineListener(scrollBMXTRANSWRAP);
		addFollowLineListener(scrollDVDAUTHOR);
		addFollowLineListener(scrollTSMUXER);
		addFollowLineListener(scrollMEDIAINFO);
		addFollowLineListener(scrollYOUTUBEDL);
		addFollowLineListener(scrollDCRAW);
		addFollowLineListener(scrollEXIFTOOL);
		addFollowLineListener(scrollXPDFREADER);
		addFollowLineListener(scrollNCNN);
		addFollowLineListener(scrollPYTHON);
	
		tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		tabbedPane.add("FFMPEG", scrollFFMPEG);
		tabbedPane.add("FFPROBE", scrollFFPROBE);
		tabbedPane.add("BMXTRANSWRAP", scrollBMXTRANSWRAP);
		tabbedPane.add("DVDAUTHOR", scrollDVDAUTHOR);
		tabbedPane.add("TSMUXER", scrollTSMUXER);
		tabbedPane.add("MEDIAINFO", scrollMEDIAINFO);
		tabbedPane.add("YT-DLP", scrollYOUTUBEDL);
		tabbedPane.add("DCRAW", scrollDCRAW);
		tabbedPane.add("EXIFTOOL", scrollEXIFTOOL);
		tabbedPane.add("XPDFREADER", scrollXPDFREADER);
		tabbedPane.add("NCNN", scrollNCNN);
		tabbedPane.add("PYTHON", scrollPYTHON);
		frmConsole.getContentPane().add(tabbedPane, BorderLayout.CENTER);
	}
	
	private void addSearchBox() {
		
		searchField = new JTextField(25);
		searchCount = new JLabel(" ");
		JButton previous = new JButton("\u25B2");
		JButton next = new JButton("\u25BC");
		previous.setToolTipText("Previous (Shift+Enter)");
		next.setToolTipText("Next (Enter)");
		previous.addActionListener(e -> search(-1));
		next.addActionListener(e -> search(1));
		
		// Keep the natural width instead of stretching across the menu bar
		searchField.setMaximumSize(searchField.getPreferredSize());
		
		menuBar.add(Box.createHorizontalStrut(15));
		menuBar.add(new JLabel(Main.language.getProperty("search") + Main.language.getProperty("colon") + " "));
		menuBar.add(searchField);
		menuBar.add(previous);
		menuBar.add(next);
		menuBar.add(Box.createHorizontalStrut(10));
		menuBar.add(searchCount);
		menuBar.add(Box.createHorizontalGlue());
		
		// Search while typing
		searchField.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) { search(0); }
			public void removeUpdate(DocumentEvent e) { search(0); }
			public void changedUpdate(DocumentEvent e) { search(0); }
		});
		
		// Search again in the newly selected tab
		tabbedPane.addChangeListener(e -> {
			searchStart = 0;
			search(0);
		});
		
		bindKey(searchField, JComponent.WHEN_FOCUSED, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "next", () -> search(1));
		bindKey(searchField, JComponent.WHEN_FOCUSED, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK), "previous", () -> search(-1));
		bindKey(searchField, JComponent.WHEN_FOCUSED, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close", () -> {
			searchField.setText("");
			((JScrollPane) tabbedPane.getSelectedComponent()).getViewport().getView().requestFocusInWindow();
		});
		
		// Ctrl+F (Cmd+F on Mac)
		KeyStroke find = KeyStroke.getKeyStroke(KeyEvent.VK_F, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
		bindKey(frmConsole.getRootPane(), JComponent.WHEN_IN_FOCUSED_WINDOW, find, "find", () -> {
			searchField.requestFocusInWindow();
			searchField.selectAll();
		});
		
		// The text areas are static, so remove the highlights when the window is closed
		frmConsole.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				clearHighlights();
			}
		});
	}
	
	private void bindKey(JComponent component, int condition, KeyStroke key, String name, Runnable action) {
		
		component.getInputMap(condition).put(key, name);
		component.getActionMap().put(name, new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				action.run();
			}
		});
	}
	
	private void clearHighlights() {
		
		if (searchedArea != null)
		{
			for (Object tag : searchTags)
				searchedArea.getHighlighter().removeHighlight(tag);
		}
		searchTags.clear();
	}
	
	// direction: 1 = next, -1 = previous, 0 = stay on the current position
	private void search(int direction) {
		
		clearHighlights();
		searchedArea = (JTextArea) ((JScrollPane) tabbedPane.getSelectedComponent()).getViewport().getView();
		
		String query = searchField.getText();
		if (query.isEmpty())
		{
			searchStart = 0;
			searchCount.setText(" ");
			return;
		}
		
		try {
			Document doc = searchedArea.getDocument();
			String text = doc.getText(0, doc.getLength());
			
			// Case insensitive search
			List<Integer> matches = new ArrayList<>();
			for (int i = 0 ; i <= text.length() - query.length() ; i++)
			{
				if (text.regionMatches(true, i, query, 0, query.length()))
				{
					matches.add(i);
					i += query.length() - 1;
				}
			}
			
			if (matches.isEmpty())
			{
				searchCount.setText("No results");
				return;
			}
			
			// First match at or after the current position
			int index = 0;
			while (index < matches.size() && matches.get(index) < searchStart)
				index++;
			
			if (direction > 0 && index < matches.size() && matches.get(index) == searchStart)
				index++;
			else if (direction < 0)
				index--;
			
			index = Math.floorMod(index, matches.size());
			searchStart = matches.get(index);
			
			Highlighter highlighter = searchedArea.getHighlighter();
			Highlighter.HighlightPainter others = new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 255, 0, 70));
			Highlighter.HighlightPainter current = new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 140, 0, 180));
			
			for (int i = 0 ; i < matches.size() ; i++)
			{
				int start = matches.get(i);
				searchTags.add(highlighter.addHighlight(start, start + query.length(), i == index ? current : others));
			}
			
			searchCount.setText((index + 1) + " / " + matches.size());
			
			// Stop following new lines so the match stays on screen
			followLine.setSelected(false);
			
			Rectangle2D position = searchedArea.modelToView2D(searchStart);
			if (position != null)
				searchedArea.scrollRectToVisible(position.getBounds());
			
		} catch (BadLocationException e) {
			e.printStackTrace();
		}
	}
}