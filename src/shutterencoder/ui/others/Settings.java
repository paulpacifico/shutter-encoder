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

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.MouseInfo;
import java.awt.Rectangle;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Area;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.TransferHandler;
import javax.swing.border.MatteBorder;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.util.SystemFileChooser;

import shutterencoder.library.FFmpeg;
import shutterencoder.library.FFprobe;
import shutterencoder.library.Ytdlp;
import shutterencoder.ui.main.Main;
import shutterencoder.ui.main.UIController;
import shutterencoder.ui.renderers.AntiAliasedRoundRectangle;
import shutterencoder.ui.videoplayer.VideoPlayerCore;
import shutterencoder.ui.videoplayer.VideoPlayerUI;
import shutterencoder.ui.videoplayer.VideoPlayerUtils;
import shutterencoder.utils.Utils;

public class Settings {

	public static JFrame frame = new JFrame();
	int scrollValue = 0;
	private JLabel quit;
	private JLabel reduce;
	private JLabel help;
	private JPanel topPanel;
	private JLabel topImage;
	private JLabel lblThreads = new JLabel(Main.language.getProperty("lblThreads"));
	public static JTextField txtThreads = new JTextField();
	private JLabel lblImageToVideo = new JLabel(Main.language.getProperty("lblImageToVideo"));
	public static JTextField txtImageDuration = new JTextField();
	private JLabel lblStrictMode = new JLabel(Main.language.getProperty("lblStrictMode"));
	public static JComboBox<String> comboStrict = new JComboBox<String>(new String [] {"experimental", "unofficial", "normal"});	
	private JLabel lblScaleMode = new JLabel(Main.language.getProperty("lblScaleMode"));
	public static JComboBox<String> comboScale = new JComboBox<String>(new String [] {"bilinear", "bicubic", "neighbor", "area", "gaussian", "sinc", "lanczos", "spline"});	
	public static JCheckBox btnPreviewOutput = new JCheckBox(Main.language.getProperty("btnPreviewOutput"));
	private JLabel lblSyncMode = new JLabel(Main.language.getProperty("lblSyncMode"));
	public static JComboBox<String> comboSync = new JComboBox<String>(new String [] {"auto", "passthrough", "cfr", "vfr", "drop"});	
	private JLabel lblLanguage = new JLabel(Main.language.getProperty("lblLanguage"));
	private JLabel lblTheme = new JLabel(Main.language.getProperty("lblTheme"));
	private static JPanel accentColor = new JPanel();
	public static JComboBox<String> comboLanguage = new JComboBox<String>();
	public static JCheckBox btnSetBab = new JCheckBox(Main.language.getProperty("btnSetBab"));
	public static JCheckBox btnExclude = new JCheckBox(Main.language.getProperty("btnExclude"));
	public static JCheckBox btnHidePath = new JCheckBox(Main.language.getProperty("btnHidePath"));
	public static JCheckBox btnLoadPreset = new JCheckBox(Main.language.getProperty("btnLoadPreset"));
	public static JComboBox<String> comboLoadPreset = new JComboBox<String>();
	public static JCheckBox btnWaitFileComplete = new JCheckBox(Main.language.getProperty("btnWaitFileComplete"));
	public static JCheckBox btnEmptyListAtEnd = new JCheckBox(Main.language.getProperty("btnEmptyListAtEnd"));
	public static JCheckBox btnEndingAction = new JCheckBox(Main.language.getProperty("btnEndingAction"));
	public static JComboBox<String> comboAction = new JComboBox<String>();
	public static JCheckBox btnDisableAnimations = new JCheckBox(Main.language.getProperty("btnDisableAnimations"));
	public static JCheckBox btnDisableSound = new JCheckBox(Main.language.getProperty("btnDisableSound"));
	public static JCheckBox btnDisableUpdate = new JCheckBox(Main.language.getProperty("btnDisableUpdate"));
	public static JCheckBox btnDisableVideoPlayer = new JCheckBox(Main.language.getProperty("btnDisableVideoPlayer"));	
	public static JCheckBox btnDisableMinimizedWindow = new JCheckBox(Main.language.getProperty("btnDisableMinimizedWindow"));	
	public static JCheckBox btnPreventSleepMode = new JCheckBox(Main.language.getProperty("btnPreventSleepMode"));
	public static JTextField txtExclude = new JTextField();
	public static JCheckBox btnCustomFFmpegPath = new JCheckBox(Main.language.getProperty("btnCustomFFmpegPath"));
	public static JTextField txtCustomFFmpegPath = new JTextField();
	public static JCheckBox btnCustomYtdlpPath = new JCheckBox(Main.language.getProperty("btnCustomFFmpegPath").replaceAll("(?i)ffmpeg", "yt-dlp"));
	public static JTextField txtCustomYtdlpPath = new JTextField();
	private JLabel defaultOutput1 = new JLabel(Main.language.getProperty("output") + "1 " + Main.language.getProperty("toDefault"));
	private JLabel defaultOutput2 = new JLabel(Main.language.getProperty("output") + "2 " + Main.language.getProperty("toDefault"));
	private JLabel defaultOutput3 = new JLabel(Main.language.getProperty("output") + "3 " + Main.language.getProperty("toDefault"));
	public static JCheckBox lastUsedOutput1 = new JCheckBox(Main.language.getProperty("lastUsed"));
	public static JCheckBox lastUsedOutput2 = new JCheckBox(Main.language.getProperty("lastUsed"));
	public static JCheckBox lastUsedOutput3 = new JCheckBox(Main.language.getProperty("lastUsed"));
	public static JLabel lblDestination1 = new JLabel(); 
	public static JLabel lblDestination2 = new JLabel(); 
	public static JLabel lblDestination3 = new JLabel(); 
	public static boolean videoWebCaseMetadata = false;
	public static boolean videoWebCaseSubtitles = false;
	public static Integer savedDayOfYear = 0;
	public static boolean modelIsSaving;
	
	private static int MousePositionX;
	private static int MousePositionY;
	
	public Settings() {
				
		//For saving	
		btnExclude.setName("btnExclude");
		txtExclude.setName("txtExclude");
		btnHidePath.setName("btnHidePath");
		btnLoadPreset.setName("btnLoadPreset");
		comboLoadPreset.setName("comboLoadPreset");
		btnPreviewOutput.setName("btnPreviewOutput");
		btnWaitFileComplete.setName("btnWaitFileComplete");
		btnSetBab.setName("btnSetBab");
		btnDisableAnimations.setName("btnDisableAnimations");
		btnDisableSound.setName("btnDisableSound");	
		btnDisableUpdate.setName("btnDisableUpdate");
		btnDisableVideoPlayer.setName("btnDisableVideoPlayer");
		btnDisableMinimizedWindow.setName("btnDisableMinimizedWindow");
		btnPreventSleepMode.setName("btnPreventSleepMode");
		btnEmptyListAtEnd.setName("btnEmptyListAtEnd");
		btnCustomFFmpegPath.setName("btnCustomFFmpegPath");
		txtCustomFFmpegPath.setName("txtCustomFFmpegPath");
		btnCustomYtdlpPath.setName("btnCustomYtdlpPath");
		txtCustomYtdlpPath.setName("txtCustomYtdlpPath");
		lblDestination1.setName("lblDestination1");
		lblDestination2.setName("lblDestination2");
		lblDestination3.setName("lblDestination3");
		lastUsedOutput1.setName("lastUsedOutput1");
		lastUsedOutput2.setName("lastUsedOutput2");
		lastUsedOutput3.setName("lastUsedOutput3");
		comboStrict.setName("comboStrict");
		comboScale.setName("comboScale");
		comboSync.setName("comboSync");
		txtThreads.setName("txtThreads");
		txtImageDuration.setName("txtImageDuration");
		comboLanguage.setName("comboLanguage");

		frame.setSize(370, Main.frame.getHeight());		
		if (Main.getLanguage.equals(Locale.of("ru").getDisplayLanguage()) || Main.getLanguage.equals(Locale.of("uk").getDisplayLanguage()))
		{
			frame.setSize(frame.getWidth() + 50, frame.getHeight());
		}
		
		frame.getContentPane().setBackground(Utils.background);
		frame.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
		
		if (System.getProperty("os.name").contains("Mac") == false)
			frame.setIconImage(new ImageIcon(getClass().getClassLoader().getResource("resources/icon.png")).getImage());
		
		frame.setTitle(Main.language.getProperty("frameSettings"));
		frame.setForeground(Color.WHITE);
		frame.getContentPane().setLayout(null); 
		frame.setResizable(false);			
		frame.setUndecorated(true);
		Area shape1 = new Area(new AntiAliasedRoundRectangle(0, 0, frame.getWidth(), frame.getHeight(), 15, 15));
        Area shape2 = new Area(new AntiAliasedRoundRectangle(0, frame.getHeight() - 15, frame.getWidth(), 15, 15, 15));
        shape1.add(shape2);
		frame.setShape(shape1);
		frame.getRootPane().setBorder(BorderFactory.createMatteBorder(0, 1, 1, 1, new Color(45,45,45)));
		
		if (System.getProperty("os.name").contains("Mac") == false)
			frame.setIconImage(new ImageIcon((getClass().getClassLoader().getResource("resources/icon.png"))).getImage());
				
		topPanel();
		
		JScrollBar scrollBar = new JScrollBar();		
		scrollBar.setBackground(Utils.background);
		scrollBar.setOrientation(JScrollBar.VERTICAL);
		scrollBar.setSize(11, frame.getHeight() - topPanel.getHeight());
		scrollBar.setLocation(frame.getWidth() - scrollBar.getWidth() - 2, topPanel.getHeight());
		
		scrollBar.addAdjustmentListener(new AdjustmentListener(){
			
			public void adjustmentValueChanged(AdjustmentEvent ae) {
					int scrollIncrement = scrollBar.getValue() - scrollValue;
					for (Component c : frame.getContentPane().getComponents())
					{
						if (c instanceof JScrollBar == false)
						{
							if (c.getName() == null 
							|| (c.getName().equals("backgroundPanel") == false
								&& c.getName().equals("btnReset") == false
								&& c.getName().equals("donate") == false
								&& c.getName().equals("topPanel") == false))
							{
								c.setLocation(c.getLocation().x, c.getLocation().y - scrollIncrement);
							}
						}
					}
					scrollValue = scrollBar.getValue();
		      }			
			
		});
		
		frame.getContentPane().add(scrollBar);
				
		JPanel backgroundPanel = new JPanel();
		backgroundPanel.setName("backgroundPanel");
		backgroundPanel.setLayout(null);
		backgroundPanel.setBackground(Utils.background);
		backgroundPanel.setOpaque(true);
		backgroundPanel.setSize(frame.getWidth(), 50);
		backgroundPanel.setLocation(0, frame.getHeight() - backgroundPanel.getHeight());	
		frame.getContentPane().add(backgroundPanel);
		
		btnHidePath.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnHidePath.setBounds(12, 34, btnHidePath.getPreferredSize().width, 16);
		frame.getContentPane().add(btnHidePath);
		
		btnHidePath.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				Main.fileList.repaint();
			}
			
		});
		
		btnLoadPreset.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnLoadPreset.setBounds(12, btnHidePath.getLocation().y + btnHidePath.getHeight() + 10, btnLoadPreset.getPreferredSize().width, 16);
		frame.getContentPane().add(btnLoadPreset);
		
		btnLoadPreset.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent arg0) {

				int index = comboLoadPreset.getSelectedIndex();
				
				if (btnLoadPreset.isSelected())
				{
					comboLoadPreset.setEnabled(true);
					comboLoadPreset.removeAllItems();
					
					if (Functions.functionsFolder.exists())
					{
						if (Functions.functionsFolder.listFiles().length != 0)
						{
							for (File f : Functions.functionsFolder.listFiles())
							{
								if (f.getName().toString().equals(".DS_Store") == false)
								{
									comboLoadPreset.addItem(f.getName());
								}
							}
						}
						else
						{
							btnLoadPreset.setSelected(false);
							comboLoadPreset.setEnabled(false);
						}
						
						comboLoadPreset.setSelectedIndex(index);
					}
					else
					{
						btnLoadPreset.setSelected(false);
						comboLoadPreset.setEnabled(false);
					}
				}
				else
				{
					comboLoadPreset.setEnabled(false);
				}
			}
			
		});
			
		try {
			if (Functions.functionsFolder.exists())
			{
				if (Functions.functionsFolder.listFiles().length != 0)
				{
					for (File f : Functions.functionsFolder.listFiles())
					{
						if (f.getName().toString().equals(".DS_Store") == false)
						{
							comboLoadPreset.addItem(f.getName());
						}
					}
				}
			}
		} catch (Exception e) {}
		
		comboLoadPreset.setEnabled(false);
		comboLoadPreset.setFont(new Font(Main.mainFont, Font.PLAIN, 10));
		comboLoadPreset.setEditable(false);
		comboLoadPreset.setBounds(btnLoadPreset.getX() + btnLoadPreset.getWidth() + 6, btnLoadPreset.getLocation().y - 4,  frame.getWidth() - (btnLoadPreset.getLocation().x + btnLoadPreset.getWidth()) - 32, 22);
		comboLoadPreset.setMaximumRowCount(10);	
		frame.getContentPane().add(comboLoadPreset);
		
		btnWaitFileComplete.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnWaitFileComplete.setBounds(12, btnLoadPreset.getLocation().y + btnLoadPreset.getHeight() + 10, btnWaitFileComplete.getPreferredSize().width, 16);
		frame.getContentPane().add(btnWaitFileComplete);
				
		btnExclude.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnExclude.setBounds(12, btnWaitFileComplete.getLocation().y + btnWaitFileComplete.getHeight() + 10, btnExclude.getPreferredSize().width, 16);
		frame.getContentPane().add(btnExclude);
		
		btnExclude.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				if (btnExclude.isSelected())
				{
					txtExclude.setEnabled(true);
				}
				else
				{
					txtExclude.setEnabled(false);
				}
			}
			
		});
				
		if (btnExclude.isSelected())
			txtExclude.setEnabled(true);
		else
			txtExclude.setEnabled(false);
		
		txtExclude.setColumns(10);
		txtExclude.setEnabled(false);
		txtExclude.setText("*.xml,*.bin,*.ind,*.ctg,*.mif,*.sif,*.cpf,*.cif,*.bdm");
		txtExclude.setFont(new Font("SansSerif", Font.PLAIN, 12));
		txtExclude.setBounds(btnExclude.getLocation().x + btnExclude.getWidth() + 6, btnExclude.getLocation().y - 2, frame.getWidth() - (btnExclude.getLocation().x + btnExclude.getWidth()) - 32, 21);
		frame.getContentPane().add(txtExclude);	
				
		btnSetBab.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnSetBab.setBounds(12, btnExclude.getLocation().y + btnExclude.getHeight() + 10, btnSetBab.getPreferredSize().width, 16);
		frame.getContentPane().add(btnSetBab);
		
		btnDisableAnimations.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnDisableAnimations.setBounds(12, btnSetBab.getLocation().y + btnSetBab.getHeight() + 10, btnDisableAnimations.getPreferredSize().width, 16);
		frame.getContentPane().add(btnDisableAnimations);
		
		btnDisableSound.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnDisableSound.setBounds(12, btnDisableAnimations.getLocation().y + btnDisableAnimations.getHeight() + 10, btnDisableSound.getPreferredSize().width, 16);
		frame.getContentPane().add(btnDisableSound);

		btnDisableUpdate.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnDisableUpdate.setBounds(12, btnDisableSound.getLocation().y + btnDisableSound.getHeight() + 10, btnDisableUpdate.getPreferredSize().width, 16);
		frame.getContentPane().add(btnDisableUpdate);
		
		btnDisableVideoPlayer.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnDisableVideoPlayer.setBounds(12, btnDisableUpdate.getLocation().y + btnDisableUpdate.getHeight() + 10, btnDisableVideoPlayer.getPreferredSize().width, 16);
		frame.getContentPane().add(btnDisableVideoPlayer);
		
		btnDisableVideoPlayer.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {

				if (btnDisableVideoPlayer.isSelected())
				{
					Main.caseDisplay.setVisible(false);
					Main.caseDisplay.setSelected(false);
					
					if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionWeb")) == false)
						Main.frame.setBounds(Main.frame.getX() + (Main.frame.getWidth() - 664) / 2, Main.frame.getY(), 664, Main.frame.getHeight());
					
					// Waveform
					if (VideoPlayerUtils.addWaveformIsRunning)
					{		
						VideoPlayerUtils.stopWaveformCreation();
						
						try {
							VideoPlayerUtils.addWaveform.join();
						} catch (InterruptedException er) {
						    Thread.currentThread().interrupt();
						}
					}
				}
				else
				{
					Main.caseDisplay.setVisible(true);
					
					if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionWeb")) == false)
						Main.frame.setBounds(Main.frame.getX() - 332, Main.frame.getY(), 1350, Main.frame.getHeight());
				}
				
				UIController.changeWidth();				
				

				if (FFprobe.totalLength <= 40 || Main.caseEnableSequence.isSelected() || btnDisableVideoPlayer.isSelected())
				{
					VideoPlayerUI.setPlayerButtons(false);
				}
				else
				{
					if (VideoPlayerCore.setTime != null && VideoPlayerCore.setTime.isAlive())
					{
						try {
							VideoPlayerCore.setTime.join();
						} catch (InterruptedException e) {
						    Thread.currentThread().interrupt();
						}
					}
					
					VideoPlayerCore.playerStop();	
					
					VideoPlayerUI.setPlayerButtons(true);
				}
			}
			
		});
		
		btnDisableMinimizedWindow.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnDisableMinimizedWindow.setBounds(12, btnDisableVideoPlayer.getLocation().y + btnDisableVideoPlayer.getHeight() + 10, btnDisableMinimizedWindow.getPreferredSize().width, 16);
		frame.getContentPane().add(btnDisableMinimizedWindow);
		
		btnPreventSleepMode.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnPreventSleepMode.setBounds(12, btnDisableMinimizedWindow.getLocation().y + btnDisableMinimizedWindow.getHeight() + 10, btnPreventSleepMode.getPreferredSize().width, 16);
		frame.getContentPane().add(btnPreventSleepMode);
		
		btnEmptyListAtEnd.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnEmptyListAtEnd.setBounds(12, btnPreventSleepMode.getLocation().y + btnPreventSleepMode.getHeight() + 10, btnEmptyListAtEnd.getPreferredSize().width, 16);
		frame.getContentPane().add(btnEmptyListAtEnd);
		
		btnEndingAction.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnEndingAction.setBounds(12, btnEmptyListAtEnd.getLocation().y + btnEmptyListAtEnd.getHeight() + 10, btnEndingAction.getPreferredSize().width, 16);
		frame.getContentPane().add(btnEndingAction);
		
		btnEndingAction.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				if (btnEndingAction.isSelected())
					comboAction.setEnabled(true);
				else
					comboAction.setEnabled(false);
			}
			
		});
		
		if (comboAction.getModel().getSize() == 0)
		{
			comboAction.setModel(new DefaultComboBoxModel<String>(new String [] {
					Main.language.getProperty("lblActionClose"), 
					Main.language.getProperty("lblActionShutdown")
					}));
			comboAction.setSelectedIndex(1);	
			comboAction.setFont(new Font(Main.mainFont, Font.PLAIN, 10));
			comboAction.setEditable(false);
			comboAction.setBounds(btnEndingAction.getX() + btnEndingAction.getWidth() + 6, btnEndingAction.getLocation().y - 4,  frame.getWidth() - (btnEndingAction.getLocation().x + btnEndingAction.getWidth()) - 32, 22);
			comboAction.setMaximumRowCount(10);
		}
		comboAction.setEnabled(false);
		frame.getContentPane().add(comboAction);
			
		btnCustomFFmpegPath.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnCustomFFmpegPath.setBounds(12, btnEndingAction.getLocation().y + btnEndingAction.getHeight() + 10, btnCustomFFmpegPath.getPreferredSize().width, 16);
		frame.getContentPane().add(btnCustomFFmpegPath);
		
		btnCustomFFmpegPath.addActionListener(new ActionListener(){
		
			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				if (btnCustomFFmpegPath.isSelected())
				{
					txtCustomFFmpegPath.setEnabled(true);
					
					if (Settings.txtCustomFFmpegPath.getText().equals("") == false)
					{
						FFmpeg.PathToFFMPEG = Settings.txtCustomFFmpegPath.getText();
					}
				}
				else
				{
					txtCustomFFmpegPath.setEnabled(false);
					
					FFmpeg.getFFmpegPath();
				}	
				
				if (VideoPlayerCore.videoPath != null)
				{
					VideoPlayerUI.btnStop.doClick();					
				}
			}
		});

		txtCustomFFmpegPath.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		
		if (btnCustomFFmpegPath.isSelected())
		{
			txtCustomFFmpegPath.setEnabled(true);
		}
		else
			txtCustomFFmpegPath.setEnabled(false);
				
		txtCustomFFmpegPath.setText("/usr/bin/ffmpeg");			
		txtCustomFFmpegPath.setBounds(btnCustomFFmpegPath.getX() + btnCustomFFmpegPath.getWidth() + 6, btnCustomFFmpegPath.getLocation().y - 3,  frame.getWidth() - (btnCustomFFmpegPath.getLocation().x + btnCustomFFmpegPath.getWidth()) - 32, 21);
		frame.getContentPane().add(txtCustomFFmpegPath);
				
		txtCustomFFmpegPath.addKeyListener(new KeyListener() {

			@Override
			public void keyPressed(KeyEvent arg0) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				
				if (txtCustomFFmpegPath.getText().length() > 0 && e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (btnCustomFFmpegPath.isSelected())
					{
						txtCustomFFmpegPath.setEnabled(true);
						
						if (Settings.txtCustomFFmpegPath.getText().equals("") == false)
						{
							FFmpeg.PathToFFMPEG = Settings.txtCustomFFmpegPath.getText();
						}
					}
					else
					{
						txtCustomFFmpegPath.setEnabled(false);
						
						FFmpeg.getFFmpegPath();
					}	
					
					if (VideoPlayerCore.videoPath != null)
					{
						VideoPlayerUI.btnStop.doClick();					
					}
				}
				
			}

			@Override
			public void keyTyped(KeyEvent arg0) {
			}
			
		});
		
		btnCustomYtdlpPath.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnCustomYtdlpPath.setBounds(12, btnCustomFFmpegPath.getLocation().y + btnCustomFFmpegPath.getHeight() + 10, btnCustomYtdlpPath.getPreferredSize().width, 16);
		frame.getContentPane().add(btnCustomYtdlpPath);
		
		btnCustomYtdlpPath.addActionListener(new ActionListener(){
		
			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				txtCustomYtdlpPath.setEnabled(btnCustomYtdlpPath.isSelected());
				Ytdlp.checkYOUTUBEDL();
			}
		});
		
		txtCustomYtdlpPath.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		txtCustomYtdlpPath.setEnabled(btnCustomYtdlpPath.isSelected());
		txtCustomYtdlpPath.setText("/usr/bin/yt-dlp");
		txtCustomYtdlpPath.setBounds(btnCustomYtdlpPath.getX() + btnCustomYtdlpPath.getWidth() + 6, btnCustomYtdlpPath.getLocation().y - 3,  frame.getWidth() - (btnCustomYtdlpPath.getLocation().x + btnCustomYtdlpPath.getWidth()) - 32, 21);
		frame.getContentPane().add(txtCustomYtdlpPath);
		
		txtCustomYtdlpPath.addActionListener(new ActionListener(){
		
			@Override
			public void actionPerformed(ActionEvent arg0) { //Enter key
				
				Ytdlp.checkYOUTUBEDL();
			}
		});
		
		btnPreviewOutput.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		btnPreviewOutput.setBounds(12, btnCustomYtdlpPath.getLocation().y + btnCustomYtdlpPath.getHeight() + 10, btnPreviewOutput.getPreferredSize().width, 16);
		frame.getContentPane().add(btnPreviewOutput);
			
		btnPreviewOutput.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); //Use VideoPlayer.resizeAll and reload the frame
				VideoPlayerUI.resizeAll();				
			}
			
		});
		
		lblStrictMode.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblStrictMode.setBounds(12, btnPreviewOutput.getLocation().y + btnPreviewOutput.getHeight() + 10, lblStrictMode.getPreferredSize().width, 16);
		frame.getContentPane().add(lblStrictMode);
		
		comboStrict.setFont(new Font(Main.mainFont, Font.PLAIN, 10));
		comboStrict.setEditable(false);
		comboStrict.setBounds(lblStrictMode.getX() + lblStrictMode.getWidth() + 6, lblStrictMode.getLocation().y - 4, comboStrict.getPreferredSize().width, 22);
		comboStrict.setMaximumRowCount(10);
		frame.getContentPane().add(comboStrict);
		
		lblScaleMode.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblScaleMode.setBounds(12, lblStrictMode.getLocation().y + lblStrictMode.getHeight() + 10, lblScaleMode.getPreferredSize().width, 16);
		frame.getContentPane().add(lblScaleMode);
				
		comboScale.setFont(new Font(Main.mainFont, Font.PLAIN, 10));
		comboScale.setEditable(false);
		comboScale.setSelectedItem("bicubic");
		comboScale.setBounds(lblScaleMode.getX() + lblScaleMode.getWidth() + 6, lblScaleMode.getLocation().y - 4, comboScale.getPreferredSize().width, 22);
		comboScale.setMaximumRowCount(10);
		frame.getContentPane().add(comboScale);
		
		lblSyncMode.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblSyncMode.setBounds(12, lblScaleMode.getLocation().y + lblScaleMode.getHeight() + 10, lblSyncMode.getPreferredSize().width, 16);
		frame.getContentPane().add(lblSyncMode);
		
		comboSync.setFont(new Font(Main.mainFont, Font.PLAIN, 10));
		comboSync.setEditable(false);
		comboSync.setSelectedItem("auto");
		comboSync.setBounds(lblSyncMode.getX() + lblSyncMode.getWidth() + 6, lblSyncMode.getLocation().y - 4, comboSync.getPreferredSize().width, 22);
		comboSync.setMaximumRowCount(10);
		frame.getContentPane().add(comboSync);
		
		lblThreads.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblThreads.setBounds(12, lblSyncMode.getLocation().y + lblSyncMode.getHeight() + 10, lblThreads.getPreferredSize().width, lblThreads.getPreferredSize().height);
		frame.getContentPane().add(lblThreads);
		
		txtThreads.setHorizontalAlignment(SwingConstants.CENTER);
		txtThreads.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		txtThreads.setColumns(10);
		txtThreads.setBounds(lblThreads.getLocation().x + lblThreads.getWidth() + 6, lblThreads.getLocation().y - 4, 36, 21);
		frame.getContentPane().add(txtThreads);
		
		txtThreads.addKeyListener(new KeyAdapter(){

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
					e.consume(); 
				else if (txtThreads.getText().length() >= 3)
					txtThreads.setText("");				
			}			
			
		});
		
		lblImageToVideo.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblImageToVideo.setBounds(12, lblThreads.getLocation().y + lblThreads.getHeight() + 10, lblImageToVideo.getPreferredSize().width + 4, lblImageToVideo.getPreferredSize().height);
		frame.getContentPane().add(lblImageToVideo);
		
		txtImageDuration.setHorizontalAlignment(SwingConstants.CENTER);
		txtImageDuration.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		txtImageDuration.setColumns(10);
		txtImageDuration.setBounds(lblImageToVideo.getLocation().x + lblImageToVideo.getWidth() + 6, lblImageToVideo.getLocation().y - 4, 36, 21);
		frame.getContentPane().add(txtImageDuration);
		
		JLabel lblSec = new JLabel("sec");
		lblSec.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblSec.setBounds(txtImageDuration.getLocation().x + txtImageDuration.getWidth() + 4, lblImageToVideo.getLocation().y, 34, lblImageToVideo.getPreferredSize().height);
		frame.getContentPane().add(lblSec);

		txtImageDuration.addKeyListener(new KeyAdapter(){

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
					e.consume(); 
				else if (txtImageDuration.getText().length() >= 4)
					txtImageDuration.setText("");				
			}			
			
		});		
		
		lblTheme.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblTheme.setBounds(12, lblSec.getLocation().y + lblSec.getHeight() + 10, lblTheme.getPreferredSize().width + 4, lblImageToVideo.getPreferredSize().height);
		frame.getContentPane().add(lblTheme);

		accentColor = new JPanel();
		accentColor.setName("accentColor");
		accentColor.setBorder(BorderFactory.createMatteBorder(3, 3, 3, 3, Color.BLACK));
		accentColor.setBackground(Utils.themeColor);
		accentColor.setBounds(lblTheme.getLocation().x + lblTheme.getWidth() + 6, lblTheme.getLocation().y - 4, 41, 22);
		frame.getContentPane().add(accentColor);
		
		accentColor.addMouseListener(new MouseAdapter(){

			@Override
			public void mouseClicked(MouseEvent e)
			{
				Utils.themeColor = JColorChooser.showDialog(frame, Main.language.getProperty("chooseColor"), new Color(102, 158, 204));
					
				if (Utils.themeColor != null)
				{
					accentColor.setBackground(Utils.themeColor);	
					
					saveSettings();
					
					if (FFmpeg.isRunning)
						Main.btnCancel.doClick();
					
					if (FFmpeg.isRunning == false)
					{
						int reply = JOptionPane.showConfirmDialog(frame, Main.language.getProperty("restart"), Main.language.getProperty("frameSettings"), JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);	
						
						if (reply == JOptionPane.YES_OPTION) 
						{													
							Utils.restartApp(true);
						}
					}
				}
			}
    		
    	});
		
		lblLanguage.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblLanguage.setBounds(12, lblTheme.getLocation().y + lblTheme.getHeight() + 10, lblLanguage.getPreferredSize().width, lblImageToVideo.getPreferredSize().height);
		frame.getContentPane().add(lblLanguage);
			
		comboLanguage.setFont(new Font(Main.mainFont, Font.PLAIN, 10));
		comboLanguage.setEditable(false);		
		
		//load languages
		int count = 0;
		for (File f : new File(Utils.pathToLanguages).listFiles())
		{
			if (f.isHidden() == false)
			{
				count++;
			}
		}
		
		String[] data = new String[count]; //Avoid any hidden file which freeze the startup

		int d = 0;
		for (File f : new File(Utils.pathToLanguages).listFiles())
		{
			if (f.isHidden() == false)
			{
				String l[] = f.getName().split("\\.");
				
				String language = Locale.of(l[0]).getDisplayLanguage();
				String country = "";
											
				//Country
				if (l[0].contains("_"))
				{				
					String c[] = l[0].split("_");
					language = Locale.of(c[0]).getDisplayLanguage();
					country = " (" + Locale.of(c[0], c[1]).getDisplayCountry() + ")";
				}
				
				data[d] = (language + country);	
				d++;				
			}
		}
		
		//Sort
		Arrays.sort(data);
		
		//Add to comboLanguage
		for (int i = 0 ; i < data.length ; i++) 
        {
			comboLanguage.addItem(data[i].toString());
	    }
		
		//Set comboItem
		comboLanguage.setSelectedItem(Main.getLanguage);
		comboLanguage.setBounds(btnEndingAction.getX() + lblLanguage.getWidth() + 6, lblLanguage.getLocation().y - 4, comboLanguage.getPreferredSize().width, 22);
		comboLanguage.setMaximumRowCount(30);
		frame.getContentPane().add(comboLanguage);
		
		comboLanguage.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent arg0) {
				if (frame.isVisible())
				{
					saveSettings();
					
					if (FFmpeg.isRunning)
						Main.btnCancel.doClick();
					
					if (FFmpeg.isRunning == false)
					{
						int reply = JOptionPane.showConfirmDialog(frame, Main.language.getProperty("restart"), Main.language.getProperty("frameSettings"), JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);	
						
						if (reply == JOptionPane.YES_OPTION) 
						{													
							Utils.restartApp(true);
						}
					}
				}
			}
			
		});
					
		defaultOutput1.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		defaultOutput1.setBounds(12,  lblLanguage.getLocation().y + lblLanguage.getHeight() + 10, defaultOutput1.getPreferredSize().width, defaultOutput1.getPreferredSize().height);
		frame.getContentPane().add(defaultOutput1);

		if (lastUsedOutput1.isSelected())
			lblDestination1.setForeground(Color.LIGHT_GRAY);
		else
			lblDestination1.setForeground(Utils.themeColor);
		lblDestination1.setBorder(javax.swing.BorderFactory.createEmptyBorder());
		lblDestination1.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblDestination1.setBackground(Utils.background);
		if (lblDestination1.getText() == "")
		{
			if (System.getProperty("os.name").contains("Mac") || System.getProperty("os.name").contains("Linux"))
				lblDestination1.setText(System.getProperty("user.home") + "/Desktop");
			else
				lblDestination1.setText(System.getProperty("user.home") + "\\Desktop");
		}
		lblDestination1.setBounds(12, defaultOutput1.getLocation().y + defaultOutput1.getHeight() + 6, frame.getWidth() - 36, lblDestination1.getPreferredSize().height);
		frame.getContentPane().add(lblDestination1);

		lblDestination1.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
			
				if (lastUsedOutput1.isSelected() == false)
				{
					File destination = null;
					
					SystemFileChooser fc = new SystemFileChooser();
					fc.setFileSelectionMode(SystemFileChooser.DIRECTORIES_ONLY);
					fc.setCurrentDirectory(new File(System.getProperty("user.home") + "/Desktop"));

					if (fc.showOpenDialog(frame) == SystemFileChooser.APPROVE_OPTION)
					{
						destination = fc.getSelectedFile();
						
						//Montage du chemin UNC
						if (System.getProperty("os.name").contains("Windows") && destination.toString().substring(0, 2).equals("\\\\"))
							destination = Utils.UNCPath(destination);
						
						if (destination.isFile())
							lblDestination1.setText(destination.getParent());
						else
							lblDestination1.setText(destination.toString());
						
						if (destination.toString().equals(System.getProperty("user.home") + "/Desktop") == false
						&& destination.toString().equals(System.getProperty("user.home") + "\\Desktop") == false)
						{
							Main.lblDestination1.setText(destination.toString());
							Main.caseChangeFolder1.setSelected(true);
							Main.caseOpenFolderAtEnd1.setSelected(false);
						}
					}
				}
			}

			@Override
			public void mouseEntered(MouseEvent arg0) {
				if (lastUsedOutput1.isSelected() == false)
					lblDestination1.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}

			@Override
			public void mouseExited(MouseEvent arg0) {
				lblDestination1.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));				
			}

			@Override
			public void mousePressed(MouseEvent arg0) {
			}

			@Override
			public void mouseReleased(MouseEvent arg0) {
			}
		});
			
		lastUsedOutput1.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lastUsedOutput1.setBounds(defaultOutput1.getX() + defaultOutput1.getWidth() + 10, defaultOutput1.getLocation().y, lastUsedOutput1.getPreferredSize().width, 16);
		frame.getContentPane().add(lastUsedOutput1);
		
		lastUsedOutput1.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				if (lastUsedOutput1.isSelected())
					lblDestination1.setForeground(Color.LIGHT_GRAY);
				else
					lblDestination1.setForeground(Utils.themeColor);				
			}	
		});
		
		defaultOutput2.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		defaultOutput2.setBounds(12,  lblDestination1.getLocation().y + lblDestination1.getHeight() + 10, defaultOutput2.getPreferredSize().width, defaultOutput2.getPreferredSize().height);
		frame.getContentPane().add(defaultOutput2);
		
		if (lastUsedOutput2.isSelected())
			lblDestination2.setForeground(Color.LIGHT_GRAY);
		else
			lblDestination2.setForeground(Utils.themeColor);
		lblDestination2.setBorder(javax.swing.BorderFactory.createEmptyBorder());
		lblDestination2.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblDestination2.setBackground(Utils.background);
		if (lblDestination2.getText() == "")
		{
			if (System.getProperty("os.name").contains("Mac") || System.getProperty("os.name").contains("Linux"))
				lblDestination2.setText(System.getProperty("user.home") + "/Desktop");
			else
				lblDestination2.setText(System.getProperty("user.home") + "\\Desktop");
		}
		lblDestination2.setBounds(12, defaultOutput2.getLocation().y + defaultOutput2.getHeight() + 6, frame.getWidth() - 36, lblDestination2.getPreferredSize().height);
		frame.getContentPane().add(lblDestination2);

		lblDestination2.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
				if (lastUsedOutput2.isSelected() == false)
				{
					File destination = null;
					
					SystemFileChooser fc = new SystemFileChooser();
					fc.setFileSelectionMode(SystemFileChooser.DIRECTORIES_ONLY);
					fc.setCurrentDirectory(new File(System.getProperty("user.home") + "/Desktop"));

					if (fc.showOpenDialog(frame) == SystemFileChooser.APPROVE_OPTION)
					{	
						destination = fc.getSelectedFile();
				
						//Montage du chemin UNC
						if (System.getProperty("os.name").contains("Windows") && destination.toString().substring(0, 2).equals("\\\\"))
							destination =Utils.UNCPath(destination);
						
						if (destination.isFile())
							lblDestination2.setText(destination.getParent());
						else
							lblDestination2.setText(destination.toString());		
					}
				}
			}

			@Override
			public void mouseEntered(MouseEvent arg0) {
				if (lastUsedOutput2.isSelected() == false)
					lblDestination2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}

			@Override
			public void mouseExited(MouseEvent arg0) {
				lblDestination2.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));				
			}

			@Override
			public void mousePressed(MouseEvent arg0) {
			}

			@Override
			public void mouseReleased(MouseEvent arg0) {
			}
		});
		
		lastUsedOutput2.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lastUsedOutput2.setBounds(defaultOutput2.getX() + defaultOutput2.getWidth() + 10, defaultOutput2.getLocation().y, lastUsedOutput2.getPreferredSize().width, 16);
		frame.getContentPane().add(lastUsedOutput2);
		
		lastUsedOutput2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				if (lastUsedOutput2.isSelected())
					lblDestination2.setForeground(Color.LIGHT_GRAY);
				else
					lblDestination2.setForeground(Utils.themeColor);				
			}	
		});
		
		defaultOutput3.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		defaultOutput3.setBounds(12,  lblDestination2.getLocation().y + lblDestination2.getHeight() + 10, defaultOutput3.getPreferredSize().width, defaultOutput3.getPreferredSize().height);
		frame.getContentPane().add(defaultOutput3);
		
		if (lastUsedOutput3.isSelected())
			lblDestination3.setForeground(Color.LIGHT_GRAY);
		else
			lblDestination3.setForeground(Utils.themeColor);
		lblDestination3.setBorder(javax.swing.BorderFactory.createEmptyBorder());
		lblDestination3.setFont(new Font("SansSerif", Font.PLAIN, 12));
		lblDestination3.setBackground(Utils.background);
		if (lblDestination3.getText() == "")
		{
			if (System.getProperty("os.name").contains("Mac") || System.getProperty("os.name").contains("Linux"))
				lblDestination3.setText(System.getProperty("user.home") + "/Desktop");
			else
				lblDestination3.setText(System.getProperty("user.home") + "\\Desktop");
		}
		lblDestination3.setBounds(12, defaultOutput3.getLocation().y + defaultOutput3.getHeight() + 6, frame.getWidth() - 36, lblDestination3.getPreferredSize().height);
		frame.getContentPane().add(lblDestination3);
		
		lblDestination3.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {		
				
				if (lastUsedOutput3.isSelected() == false)
				{
					File destination = null;
					
					SystemFileChooser fc = new SystemFileChooser();
					fc.setFileSelectionMode(SystemFileChooser.DIRECTORIES_ONLY);
					fc.setCurrentDirectory(new File(System.getProperty("user.home") + "/Desktop"));

					if (fc.showOpenDialog(frame) == SystemFileChooser.APPROVE_OPTION)
					{	
						destination = fc.getSelectedFile();
						
						//Montage du chemin UNC
						if (System.getProperty("os.name").contains("Windows") && destination.toString().substring(0, 2).equals("\\\\"))
							destination =Utils.UNCPath(destination);
						
						if (destination.isFile())
							lblDestination3.setText(destination.getParent());
						else
							lblDestination3.setText(destination.toString());					
					}
				}
			}

			@Override
			public void mouseEntered(MouseEvent arg0) {
				if (lastUsedOutput3.isSelected() == false)
					lblDestination3.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}

			@Override
			public void mouseExited(MouseEvent arg0) {
				lblDestination3.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));				
			}

			@Override
			public void mousePressed(MouseEvent arg0) {
			}

			@Override
			public void mouseReleased(MouseEvent arg0) {
			}
		});
		
		lastUsedOutput3.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lastUsedOutput3.setBounds(defaultOutput3.getX() + defaultOutput3.getWidth() + 10, defaultOutput3.getLocation().y, lastUsedOutput3.getPreferredSize().width, 16);
		frame.getContentPane().add(lastUsedOutput3);
		
		lastUsedOutput3.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				if (lastUsedOutput3.isSelected())
					lblDestination3.setForeground(Color.LIGHT_GRAY);
				else
					lblDestination3.setForeground(Utils.themeColor);				
			}	
		});
				
		// Drag & Drop
		lblDestination1.setTransferHandler(new OutputTransferHandler());
		lblDestination2.setTransferHandler(new OutputTransferHandler());
		lblDestination3.setTransferHandler(new OutputTransferHandler());
		
		JButton btnReset = new JButton(Main.language.getProperty("btnReset"));
		btnReset.setName("btnReset");
		btnReset.setFont(new Font(Main.boldFont, Font.PLAIN, 12));
		btnReset.setSize(btnReset.getPreferredSize().width + 4, 21);
		btnReset.setLocation(backgroundPanel.getWidth() / 2 - (btnReset.getWidth() + 14), backgroundPanel.getHeight() / 2 - btnReset.getHeight() / 2);
		backgroundPanel.add(btnReset);

		btnReset.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				int reply = JOptionPane.showConfirmDialog(frame,
						Main.language.getProperty("areYouSure"),
						Main.language.getProperty("frameSettings"), JOptionPane.YES_NO_OPTION,
						JOptionPane.PLAIN_MESSAGE);					
				if (reply == JOptionPane.YES_OPTION) 
				{	
					if (Main.settingsXML.exists())
						Main.settingsXML.delete();
					
					Utils.restartApp(false);
				
					System.exit(0);
				}
				
			}
		
		});
		
		JButton donate;		
		if (Main.getLanguage.equals(Locale.of("fr").getDisplayLanguage()))
			donate = new JButton("Faire un don");
		else
			donate = new JButton("Donate");
		
		donate.setName("donate");
		donate.setFont(new Font(Main.boldFont, Font.PLAIN, 12));
		donate.setSize(donate.getPreferredSize().width, donate.getPreferredSize().height);
		donate.setLocation(backgroundPanel.getWidth() / 2 + 14, backgroundPanel.getHeight() / 2 - donate.getHeight() / 2);
		backgroundPanel.add(donate);

		donate.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent arg0) {				
				try {
		            Desktop.getDesktop().browse(new URI("https://donate.stripe.com/28o29m0QwfRZ4U0cMM"));
		        } catch (IOException | URISyntaxException e) {}
			}

			@Override
			public void mouseEntered(MouseEvent arg0) {
				frame.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}

			@Override
			public void mouseExited(MouseEvent arg0) {
				frame.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
			}

			@Override
			public void mousePressed(MouseEvent arg0) {
			}

			@Override
			public void mouseReleased(MouseEvent arg0) {
			}
			
		});
					
		frame.addMouseWheelListener(new MouseWheelListener(){

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				scrollBar.setValue(scrollBar.getValue() + e.getWheelRotation() * 10);				
			}
			
		});
		
		frame.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
			}

			@Override
			public void mousePressed(MouseEvent e) {
			}

			@Override
			public void mouseReleased(MouseEvent e) {
			}

			@Override
			public void mouseEntered(MouseEvent e) {
			}

			@Override
			public void mouseExited(MouseEvent e) {
				lblDestination1.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 0));
				lblDestination2.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 0));
				lblDestination3.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 0));
			}

		});
		
		frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
            	if (txtThreads.getText().isEmpty() ||  txtThreads.getText() == null)
            		txtThreads.setText("0");
            		
				Settings.saveSettings();
            }
        });

		scrollBar.setMaximum((lastUsedOutput3.getY() + backgroundPanel.getHeight()) - backgroundPanel.getY());
		
		loadSettings();
		
	}
	
	private void topPanel() {
		
		topPanel = new JPanel();	
		topPanel.setName("topPanel");
		topPanel.setBackground(Utils.background);
		topPanel.setLayout(null);
			
		quit = new JLabel(new FlatSVGIcon("resources/quit.svg", 15, 15));
		quit.setHorizontalAlignment(SwingConstants.CENTER);
		quit.setBounds(frame.getSize().width - 20, 4, 15, 15);
		
		quit.addMouseListener(new MouseListener(){

			private boolean accept = false;

			@Override
			public void mouseClicked(MouseEvent e) {			
			}

			@Override
			public void mousePressed(MouseEvent e) {		
				quit.setIcon(new FlatSVGIcon("resources/quit.svg", 15, 15).setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
				    float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
				    float newBrightness = Math.min(1.0f, hsb[2] * 0.9f); 				    
				    return Color.getHSBColor(hsb[0], hsb[1], newBrightness);
				})));
				accept = true;
			}

			@Override
			public void mouseReleased(MouseEvent e) {	
				if (accept)		
				{
					quit.setIcon(new FlatSVGIcon("resources/quit.svg", 15, 15));
					
	            	if (txtThreads.getText().isEmpty() || txtThreads.getText() == null)
	            		txtThreads.setText("0");
	            		
					Settings.saveSettings();
					
					Utils.changeFrameVisibility(frame, true);
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {			
				quit.setIcon(new FlatSVGIcon("resources/quit.svg", 15, 15).setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
				    float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
				    float newBrightness = Math.min(1.0f, hsb[2] * 1.1f); 				    
				    return Color.getHSBColor(hsb[0], hsb[1], newBrightness);
				})));
			}

			@Override
			public void mouseExited(MouseEvent e) {		
				quit.setIcon(new FlatSVGIcon("resources/quit.svg", 15, 15));
				accept = false;
			}
					
		});
		
		reduce = new JLabel(new FlatSVGIcon("resources/minimize.svg", 15, 15));
		reduce.setHorizontalAlignment(SwingConstants.CENTER);
		reduce.setBounds(quit.getLocation().x - 20, 4, 15, 15);
			
		reduce.addMouseListener(new MouseListener(){
			
			private boolean accept = false;

			@Override
			public void mouseClicked(MouseEvent e) {			
			}

			@Override
			public void mousePressed(MouseEvent e) {		
				reduce.setIcon(new FlatSVGIcon("resources/minimize.svg", 15, 15).setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
				    float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
				    float newBrightness = Math.min(1.0f, hsb[2] * 0.9f); 				    
				    return Color.getHSBColor(hsb[0], hsb[1], newBrightness);
				})));
				accept = true;
			}

			@SuppressWarnings("static-access")
			@Override
			public void mouseReleased(MouseEvent e) {	
				if (accept)
				{						
					frame.setState(frame.ICONIFIED);	
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {			
				reduce.setIcon(new FlatSVGIcon("resources/minimize.svg", 15, 15).setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
				    float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
				    float newBrightness = Math.min(1.0f, hsb[2] * 1.1f); 				    
				    return Color.getHSBColor(hsb[0], hsb[1], newBrightness);
				})));
			}

			@Override
			public void mouseExited(MouseEvent e) {		
				reduce.setIcon(new FlatSVGIcon("resources/minimize.svg", 15, 15));
				accept = false;
			}
			
			
		});

		help = new JLabel(new FlatSVGIcon("resources/help.svg", 15, 15));
		help.setHorizontalAlignment(SwingConstants.CENTER);
		help.setBounds(reduce.getLocation().x - 20, 4, 15, 15);
		topPanel.add(help);

		help.addMouseListener(new MouseListener() {

			private boolean accept = false;

			@Override
			public void mouseClicked(MouseEvent e) {
			}

			@Override
			public void mousePressed(MouseEvent e) {
				help.setIcon(new FlatSVGIcon("resources/help.svg", 15, 15).setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
				    float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
				    float newBrightness = Math.min(1.0f, hsb[2] * 0.9f); 				    
				    return Color.getHSBColor(hsb[0], hsb[1], newBrightness);
				})));
				accept = true;
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if (accept)
				{
					try {
						Desktop.getDesktop().browse(new URI("https://www.shutterencoder.com/documentation/#sec-app-settings"));
					}catch(Exception er){}
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				help.setIcon(new FlatSVGIcon("resources/help.svg", 15, 15).setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
				    float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
				    float newBrightness = Math.min(1.0f, hsb[2] * 1.1f); 				    
				    return Color.getHSBColor(hsb[0], hsb[1], newBrightness);
				})));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				help.setIcon(new FlatSVGIcon("resources/help.svg", 15, 15));
				accept = false;
			}

		});
		
		topPanel.add(quit);
		topPanel.add(reduce);
		topPanel.add(help);
		topPanel.setBounds(0, 0, frame.getWidth(), 24);
		
		JLabel title = new JLabel(Main.language.getProperty("frameSettings"));
		title.setHorizontalAlignment(JLabel.CENTER);
		title.setBounds(0, 0, frame.getWidth(), 24);
		title.setFont(new Font(Main.boldFont, Font.PLAIN, 17));
		topPanel.add(title);
		
		topImage = new JLabel();
		topImage.setBackground(Utils.c42);
		topImage.setOpaque(true);
		topImage.setBorder(new MatteBorder(1, 0, 1, 0, new Color(45,45,45)));
		topImage.setBounds(title.getBounds());
		
		topPanel.add(topImage);

		frame.getContentPane().add(topPanel);
		
		topImage.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent down) {
			}

			@Override
			public void mousePressed(MouseEvent down) {
				MousePositionX = down.getPoint().x;
				MousePositionY = down.getPoint().y;					
			}

			@Override
			public void mouseReleased(MouseEvent e) {
			}

			@Override
			public void mouseEntered(MouseEvent e) {					
			}

			@Override
			public void mouseExited(MouseEvent e) {				
			}		

		 });
		
		topImage.addMouseMotionListener(new MouseMotionListener(){

			@Override
			public void mouseDragged(MouseEvent e) {
					frame.setLocation(MouseInfo.getPointerInfo().getLocation().x - MousePositionX, MouseInfo.getPointerInfo().getLocation().y - MousePositionY);	
			}

			@Override
			public void mouseMoved(MouseEvent e) {
			}
			
		});
		
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void loadSettings() {	
		
		try {
			if (Main.settingsXML.exists())
			{
				File fXmlFile = Main.settingsXML;
				DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
				DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
				Document doc = dBuilder.parse(fXmlFile);
				doc.getDocumentElement().normalize();
			
				NodeList nList = doc.getElementsByTagName("Component");
				
				for (int temp = 0; temp < nList.getLength(); temp++)
				{								
					Node nNode = nList.item(temp);
					
					if (nNode.getNodeType() == Node.ELEMENT_NODE)
					{
						Element eElement = (Element) nNode;
	
						for (Component p : frame.getContentPane().getComponents())
						{		
							if (p.getName() != "" && p.getName() != null && p.getName().equals(eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent()))
							{								
								if (p instanceof JPanel && p.getName().equals("backgroundPanel") == false)
								{						
									//Value
									String s[] = eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent().replace("]", "").replace("r=", "").replace("g=", "").replace("b=", "").split("\\[");
									String s2[] = s[1].split(",");
									((JPanel) p).setBackground(new Color(Integer.valueOf(s2[0]), Integer.valueOf(s2[1]), Integer.valueOf(s2[2])));
									
									if (p.getName().equals("accentColor"))
										Utils.themeColor = accentColor.getBackground();
								}
								else if (p instanceof JCheckBox)
								{
									//Value
									if (Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()))
									{
										if (((JCheckBox) p).isSelected() == false)
											((JCheckBox) p).doClick();
									}
									else
									{
										if (((JCheckBox) p).isSelected())
											((JCheckBox) p).doClick();
									}
																		
									//State
									((JCheckBox) p).setEnabled(Boolean.valueOf(eElement.getElementsByTagName("Enable").item(0).getFirstChild().getTextContent()));
									
									//Visible
									((JCheckBox) p).setVisible(Boolean.valueOf(eElement.getElementsByTagName("Visible").item(0).getFirstChild().getTextContent()));
								}
								else if (p instanceof JLabel 
										&& p.getName().equals("backgroundPanel") == false
										&& p.getName().equals("btnReset") == false
										&& p.getName().equals("donate") == false
										&& p.getName().equals("topPanel") == false)
								{			
									//Value
									((JLabel) p).setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
																		
									//State
									((JLabel) p).setEnabled(Boolean.valueOf(eElement.getElementsByTagName("Enable").item(0).getFirstChild().getTextContent()));
									
									//Visible
									((JLabel) p).setVisible(Boolean.valueOf(eElement.getElementsByTagName("Visible").item(0).getFirstChild().getTextContent()));	
									
									if (p.getName().equals("lblDestination1")
										&& eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent().equals(System.getProperty("user.home") + "/Desktop") == false
										&& eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent().equals(System.getProperty("user.home") + "\\Desktop") == false)
									{
										Main.lblDestination1.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
										Main.caseChangeFolder1.setSelected(true);
										Main.caseOpenFolderAtEnd1.setSelected(false);
									}
									
								}
								else if (p instanceof JComboBox)
								{				
									//Value
									((JComboBox) p).setSelectedItem(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
									
									//State
									((JComboBox) p).setEnabled(Boolean.valueOf(eElement.getElementsByTagName("Enable").item(0).getFirstChild().getTextContent()));
									
									//Visible
									((JComboBox) p).setVisible(Boolean.valueOf(eElement.getElementsByTagName("Visible").item(0).getFirstChild().getTextContent()));
								}
								else if (p instanceof JTextField)
								{
									if (eElement.getElementsByTagName("Value").item(0).getFirstChild() != null)
									{
										//Value
										((JTextField) p).setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
																			
										//State
										((JTextField) p).setEnabled(Boolean.valueOf(eElement.getElementsByTagName("Enable").item(0).getFirstChild().getTextContent()));
										
										//Visible
										((JTextField) p).setVisible(Boolean.valueOf(eElement.getElementsByTagName("Visible").item(0).getFirstChild().getTextContent()));
									}
								}
							}
						}
						
						for (Component p : Main.statusBar.getComponents())
						{
							if (p.getName() != "" && p.getName() != null && p.getName().equals("comboAccel") == false && p.getName().equals(eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent()))
							{
								if (p instanceof JComboBox)
								{															
									//Value
									((JComboBox) p).setSelectedItem(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
									
									//Visible
									((JComboBox) p).setVisible(Boolean.valueOf(eElement.getElementsByTagName("Visible").item(0).getFirstChild().getTextContent()));
									
								}
							}
						}
						
						//Open folder at end
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseOpenFolderAtEnd1"))
						{
							if (Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()) == true)
								Main.caseOpenFolderAtEnd1.setSelected(true);
							else
								Main.caseOpenFolderAtEnd1.setSelected(false);
						}
						
						//Change folder
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseChangeFolder1"))
						{
							if (Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()) == false
								&& lblDestination1.getText().equals(System.getProperty("user.home") + "/Desktop") == false
								&& lblDestination1.getText().equals(System.getProperty("user.home") + "\\Desktop") == false)
							{
								Main.caseChangeFolder1.doClick();
							}
						}
						
						//casePrefix
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("casePrefix"))
						{
							if (Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()) == true)
							{
								Main.casePrefix.setSelected(true);
								Main.txtPrefix.setEnabled(true);
							}
							else
								Main.casePrefix.setSelected(false);
						}
						
						//Prefix
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("txtPrefix"))
						{
							if (eElement.getElementsByTagName("Value").item(0).getFirstChild() != null)
							{
								Main.txtPrefix.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
							}
							else
								Main.txtPrefix.setText("");
						}
						
						//btnExtension
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("btnExtension"))
						{
							if (Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()) == true)
							{
								Main.btnExtension.setSelected(true);
								Main.txtExtension.setEnabled(true);
							}
							else
								Main.btnExtension.setSelected(false);
						}
							
						//Suffix
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("txtExtension"))
						{
							if (eElement.getElementsByTagName("Value").item(0).getFirstChild() != null)
							{
								Main.txtExtension.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
							}
							else
								Main.txtExtension.setText("");
						}
						
						//caseSubFolder
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseSubFolder"))
						{
							if (Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()) == true)
							{
								Main.caseSubFolder.setSelected(true);							
								Main.txtSubFolder.setEnabled(true);
							}
							else
								Main.caseSubFolder.setSelected(false);
						}
						
						//SubFolder
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("txtSubFolder"))
						{
							if (eElement.getElementsByTagName("Value").item(0).getFirstChild() != null)
							{
								Main.txtSubFolder.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
							}
							else
								Main.txtSubFolder.setText("");
						}
						
						//Volume video player
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("sliderVolume"))
						{
							VideoPlayerUI.sliderVolume.setValue(Integer.parseInt(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()));
						}
						
						//casePlaySound video player
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("casePlaySound"))
						{
							VideoPlayerUI.casePlaySound.setSelected(Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()));
						}
						
						//caseVuMeter video player
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseVuMeter"))
						{
							VideoPlayerUI.caseVuMeter.setSelected(Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()));
						}	
						
						//caseShowWaveform video player
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseShowWaveform"))
						{
							VideoPlayerUI.caseShowWaveform.setSelected(Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()));
						}	
						
						//caseShowThumbnails video player
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseShowThumbnails"))
						{
							VideoPlayerUI.caseShowThumbnails.setSelected(Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent()));
						}
						
						//comboPlayerQuality video player
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("comboPlayerQuality"))
						{
							VideoPlayerUI.comboPlayerQuality.setSelectedItem(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}	
											
						//FTP
						if (eElement.getParentNode().getNodeName().equals("Ftp"))
						{		
							if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("textFtp"))
							{
								Ftp.textFtp.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
							}
							else if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("textUser"))
							{
								Ftp.textUser.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
							}
						}
						
						//CaseSendMail
						if (eElement.getParentNode().getNodeName().equals("caseSendMail"))
						{
							//Value
							Main.textMail.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}
						
						//CaseStream
						if (eElement.getParentNode().getNodeName().equals("caseStream"))
						{
							//Value
							Main.textStream.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}
						
						//caseMetadata
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseMetadata"))
						{
							videoWebCaseMetadata = Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}
						
						//caseSubtitles
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("caseSubtitles"))
						{
							videoWebCaseSubtitles = Boolean.valueOf(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}
												
						//CustomFFmpeg
						if (btnCustomFFmpegPath.isSelected() && txtCustomFFmpegPath.getText().equals("") == false)
						{
							FFmpeg.PathToFFMPEG = txtCustomFFmpegPath.getText();
						}
						
						//Warning values						
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("cutKeyframesIsDisplayed"))
						{											
							Main.cutKeyframesIsDisplayed = true;
						}
						else if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("rewrapKeyframesIsDisplayed"))
						{											
							Main.rewrapKeyframesIsDisplayed = true;
						}
						else if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("conformKeyframesIsDisplayed"))
						{											
							Main.conformKeyframesIsDisplayed = true;
						}
						
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("dayOfYear"))
						{
							savedDayOfYear = Integer.parseInt(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}
						
						//Donate account
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("textMailDonate"))
						{
							Donate.textMailDonate.setText(eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent());
						}
						
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("frameLocation"))
						{
						    String s[] = eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent().split(",");
						    int x = Integer.parseInt(s[0]);
						    int y = Integer.parseInt(s[1]);

						    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
						    GraphicsDevice[] screens = ge.getScreenDevices();

						    for (GraphicsDevice screen : screens)
						    {
						        Rectangle bounds = screen.getDefaultConfiguration().getBounds();
						        
						        // Check if the saved coordinates fall within this specific monitor
						        if (bounds.contains(x, y))
						        {
						            if (Main.minHeight == 731)
						            {
						                int frameWidth = Main.extendedWidth;
						                int frameHeight = 731;

						                int centeredX = bounds.x + (bounds.width - frameWidth) / 2;
						                int centeredY = bounds.y + (bounds.height - frameHeight) / 2;

						                Main.frame.setLocation(centeredX, centeredY);
						            }
						            break;
						        }
						    }
						}
						
						//Console
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("consoleLocation"))
						{
							String s[] = eElement.getElementsByTagName("Value").item(0).getFirstChild().getTextContent().split(",");
							int x = Integer.parseInt(s[0]);
							int y = Integer.parseInt(s[1]);
							int width = Integer.parseInt(s[2]);
							int height = Integer.parseInt(s[3]);
							
							boolean canBeDisplayed = false;
	
					        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
					        GraphicsDevice[] screens = ge.getScreenDevices();
	
					        for (GraphicsDevice screen : screens) {
					            Rectangle bounds = screen.getDefaultConfiguration().getBounds();
					            if (bounds.contains(x, y)) {
					            	canBeDisplayed = true;
					                break;
					            }
					        }
					        
							if (canBeDisplayed)
							{
								Console.savedBounds = new Rectangle(x, y, width, height);
							}
						}

						//Manage functions values					
						if (eElement.getElementsByTagName("Name").item(0).getFirstChild().getTextContent().equals("comboFonctions"))
						{											
							NodeList itemNodes = eElement.getElementsByTagName("Item");
							
							int savedItemCount = Integer.valueOf(eElement.getElementsByTagName("ItemsCount").item(0).getTextContent());

							String[] items;

						    if (itemNodes.getLength() > 0)  // New XML format: individual Item elements
						    {						       
						        items = new String[itemNodes.getLength()];

						        for (int i = 0; i < itemNodes.getLength(); i++) {
						            items[i] = itemNodes.item(i).getTextContent();
						        }

						    }
						    else // Old XML format: values separated by |
						    {
						        String savedModel = eElement.getElementsByTagName("Model").item(0).getTextContent();
						        items = savedModel.split("\\|", -1);
						    }

						    // Check whether all saved functions still exist
						    boolean allFunctionsExist = true;

						    for (String item : items)
						    {
						        if (Main.functionsList.contains(item) == false)
						        {
						            allFunctionsExist = false;
						            break;
						        }
						    }

						    if (Main.functionsList.size() == savedItemCount && allFunctionsExist) //Only load the saved model in these conditions
						    {
						        Main.comboFonctions.setModel(new DefaultComboBoxModel(items));

						        Main.comboFonctions.setSelectedItem("");

						        ManageFunctions.selectedFunctions = items;

						        if (Main.functionsList.size() != items.length) {
						            ManageFunctions.selectAll.setSelected(false);
						        }
						    }
						}
					}
				}		
			}							
		} catch (Exception e) {
			e.printStackTrace();
		}		
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static void saveSettings() {	
					
		try {
			DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder documentBuilder = documentFactory.newDocumentBuilder();
			Document document = documentBuilder.newDocument();
			
			Element root = document.createElement("Settings");
			document.appendChild(root);

			//Component
			Element component = document.createElement("Component");
			
			//Type
			Element cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JFrame"));
			component.appendChild(cType);
			
			//Name
			Element cName = document.createElement("Name");
			cName.appendChild(document.createTextNode("frameLocation"));
			component.appendChild(cName);
			
			//Value
			Element cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf((int) Main.frame.getLocation().getX() + "," + (int) Main.frame.getLocation().getY() + "," + (int) Main.frame.getWidth() + "," + (int) Main.frame.getHeight())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			if (Console.frmConsole != null)
			{
				//Component
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JFrame"));
				component.appendChild(cType);
				
				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("consoleLocation"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(String.valueOf((int) Console.frmConsole.getLocation().getX() + "," + (int) Console.frmConsole.getLocation().getY() + "," + (int) Console.frmConsole.getWidth() + "," + (int) Console.frmConsole.getHeight())));
				component.appendChild(cValue);
				
				root.appendChild(component);
			}
			
			for (Component p : frame.getContentPane().getComponents())
			{
				if (p.getName() != "" && p.getName() != null)
				{
					if (p instanceof JCheckBox)
					{
						//Component
						component = document.createElement("Component");
						
						//Type
						cType = document.createElement("Type");
						cType.appendChild(document.createTextNode("JCheckBox"));
						component.appendChild(cType);
						
						//Name
						cName = document.createElement("Name");
						cName.appendChild(document.createTextNode(p.getName()));
						component.appendChild(cName);
						
						//Value
						cValue = document.createElement("Value");
						cValue.appendChild(document.createTextNode(String.valueOf(((JCheckBox) p).isSelected())));
						component.appendChild(cValue);
						
						//State
						Element cState = document.createElement("Enable");
						cState.appendChild(document.createTextNode(String.valueOf(p.isEnabled())));
						component.appendChild(cState);
						
						//Visible
						Element cVisible = document.createElement("Visible");
						cVisible.appendChild(document.createTextNode(String.valueOf(p.isVisible())));
						component.appendChild(cVisible);		
						
						root.appendChild(component);
					}
					else if (p instanceof JLabel)
					{
						//Component
						component = document.createElement("Component");
						
						//Type
						cType = document.createElement("Type");
						cType.appendChild(document.createTextNode("JLabel"));
						component.appendChild(cType);
						
						//Name
						cName = document.createElement("Name");
						cName.appendChild(document.createTextNode(p.getName()));
						component.appendChild(cName);
						
						//Value						
						cValue = document.createElement("Value");
						cValue.appendChild(document.createTextNode(((JLabel) p).getText()));
						component.appendChild(cValue);
						
						//State
						Element cState = document.createElement("Enable");
						cState.appendChild(document.createTextNode(String.valueOf(p.isEnabled())));
						component.appendChild(cState);
						
						//Visible
						Element cVisible = document.createElement("Visible");
						cVisible.appendChild(document.createTextNode(String.valueOf(p.isVisible())));
						component.appendChild(cVisible);		
						
						root.appendChild(component);
					}
					else if (p instanceof JComboBox)
					{
						if (p.getName().equals(comboLoadPreset.getName()))
						{
							if (comboLoadPreset.getItemCount() == 0)
								continue;
						}
						
						//Component
						component = document.createElement("Component");
						
						//Type
						cType = document.createElement("Type");
						cType.appendChild(document.createTextNode("JComboBox"));
						component.appendChild(cType);
															
						//Name
						cName = document.createElement("Name");
						cName.appendChild(document.createTextNode(p.getName()));
						component.appendChild(cName);
						
						//Value
						cValue = document.createElement("Value");						
						cValue.appendChild(document.createTextNode(((JComboBox) p).getSelectedItem().toString()));						
						component.appendChild(cValue);
						
						//State
						Element cState = document.createElement("Enable");
						cState.appendChild(document.createTextNode(String.valueOf(p.isEnabled())));
						component.appendChild(cState);
						
						//Visible
						Element cVisible = document.createElement("Visible");
						cVisible.appendChild(document.createTextNode(String.valueOf(p.isVisible())));
						component.appendChild(cVisible);		
						
						root.appendChild(component);
					}
					else if (p instanceof JTextField && ((JTextField) p).getText().length() > 0)
					{
						//Component
						component = document.createElement("Component");
						
						//Type
						cType = document.createElement("Type");
						cType.appendChild(document.createTextNode("JTextField"));
						component.appendChild(cType);
						
						//Name
						cName = document.createElement("Name");
						cName.appendChild(document.createTextNode(p.getName()));
						component.appendChild(cName);
						
						//Value
						cValue = document.createElement("Value");
						cValue.appendChild(document.createTextNode(((JTextField) p).getText().toString()));
						component.appendChild(cValue);
						
						//State
						Element cState = document.createElement("Enable");
						cState.appendChild(document.createTextNode(String.valueOf(p.isEnabled())));
						component.appendChild(cState);
						
						//Visible
						Element cVisible = document.createElement("Visible");
						cVisible.appendChild(document.createTextNode(String.valueOf(p.isVisible())));
						component.appendChild(cVisible);		
						
						root.appendChild(component);
					}
					else if (p instanceof JPanel)
					{
						//Component
						component = document.createElement("Component");
						
						//Type
						cType = document.createElement("Type");
						cType.appendChild(document.createTextNode("JPanel"));
						component.appendChild(cType);

						//Name
						cName = document.createElement("Name");
						cName.appendChild(document.createTextNode(p.getName()));
						component.appendChild(cName);
						
						//Value
						cValue = document.createElement("Value");
						cValue.appendChild(document.createTextNode(String.valueOf(((JPanel) p).getBackground())));
						component.appendChild(cValue);
						
						//State
						Element cState = document.createElement("Enable");
						cState.appendChild(document.createTextNode(String.valueOf(p.isEnabled())));
						component.appendChild(cState);
						
						//Visible
						Element cVisible = document.createElement("Visible");
						cVisible.appendChild(document.createTextNode(String.valueOf(p.isVisible())));
						component.appendChild(cVisible);		
						
						root.appendChild(component);
					}
				}
			}
			
			for (Component p : Main.statusBar.getComponents())
			{
				if (p.getName() != "" && p.getName() != null)
				{
					if (p instanceof JComboBox)
					{						
						//Component
						component = document.createElement("Component");
						
						//Type
						cType = document.createElement("Type");
						cType.appendChild(document.createTextNode("JComboBox"));
						component.appendChild(cType);
															
						//Name
						cName = document.createElement("Name");
						cName.appendChild(document.createTextNode(p.getName()));
						component.appendChild(cName);
												
						//Value
						cValue = document.createElement("Value");						
						cValue.appendChild(document.createTextNode(((JComboBox) p).getSelectedItem().toString()));						
						component.appendChild(cValue);
						
						//Visible
						Element cVisible = document.createElement("Visible");
						cVisible.appendChild(document.createTextNode(String.valueOf(p.isVisible())));
						component.appendChild(cVisible);		
						
						root.appendChild(component);
					}
				}
			}
						
			//Open folder at end
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode(Main.caseOpenFolderAtEnd1.getName()));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(Main.caseOpenFolderAtEnd1.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//Change folder
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode(Main.caseChangeFolder1.getName()));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(Main.caseChangeFolder1.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//casePrefix
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode(Main.casePrefix.getName()));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(Main.casePrefix.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//Prefix
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JTextField"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode("txtPrefix"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");				
			cValue.appendChild(document.createTextNode(Main.txtPrefix.getText().toString()));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//btnExtension
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode(Main.btnExtension.getName()));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(Main.btnExtension.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//Suffix
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JTextField"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode("txtExtension"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");				
			cValue.appendChild(document.createTextNode(Main.txtExtension.getText().toString()));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//caseSubFolder
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode(Main.caseSubFolder.getName()));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(Main.caseSubFolder.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//SubFolder
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JTextField"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode("txtSubFolder"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");				
			cValue.appendChild(document.createTextNode(Main.txtSubFolder.getText().toString()));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//Volume video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JSlider"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("sliderVolume"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(VideoPlayerUI.sliderVolume.getValue())));
			component.appendChild(cValue);	
			
			root.appendChild(component);
			
			//casePlaySound video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("casePlaySound"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(VideoPlayerUI.casePlaySound.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//caseVuMeter video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("caseVuMeter"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(VideoPlayerUI.caseVuMeter.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//caseShowWaveform video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("caseShowWaveform"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(VideoPlayerUI.caseShowWaveform.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//caseShowThumbnails video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("caseShowThumbnails"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(VideoPlayerUI.caseShowThumbnails.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);
			
			//comboQuality video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JComboBox"));
			component.appendChild(cType);
												
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode("comboPlayerQuality"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");						
			cValue.appendChild(document.createTextNode(VideoPlayerUI.comboPlayerQuality.getSelectedItem().toString()));						
			component.appendChild(cValue);
			
			//Visible
			Element cVisible = document.createElement("Visible");
			cVisible.appendChild(document.createTextNode(String.valueOf(VideoPlayerUI.comboPlayerQuality.isVisible())));
			component.appendChild(cVisible);
			
			root.appendChild(component);
			/*
			//caseGPU video player
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("caseGPU"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			cValue.appendChild(document.createTextNode(String.valueOf(VideoPlayer.caseGPU.isSelected())));
			component.appendChild(cValue);
			
			root.appendChild(component);*/
			
			//FTP
			Element ftp = document.createElement("Ftp");
			
			if (Ftp.textFtp != null && Ftp.textFtp.getText().length() > 0)
			{
				//Component
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JTextField"));
				component.appendChild(cType);
				
				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("textFtp"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");				
				cValue.appendChild(document.createTextNode(Ftp.textFtp.getText().toString()));
				component.appendChild(cValue);
					
				ftp.appendChild(component);
			}
			
			if (Ftp.textUser != null && Ftp.textUser.getText().length() > 0)
			{
				//Component
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JTextField"));
				component.appendChild(cType);
				
				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("textUser"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(Ftp.textUser.getText().toString()));
				component.appendChild(cValue);
					
				ftp.appendChild(component);		
			}
			
			if (Ftp.textFtp != null && Ftp.textFtp.getText().length() > 0 || Ftp.textUser != null && Ftp.textUser.getText().length() > 0)
				root.appendChild(ftp);
						
			//CaseSendMail	
			if (Main.textMail != null && Main.textMail.getText().length() > 0 && Main.textMail.getText().equals(Main.language.getProperty("textMail")) == false)
			{
				Element sendMail = document.createElement("caseSendMail");
				
				//Component
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JTextField"));
				component.appendChild(cType);
				
				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("textMail"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(Main.textMail.getText().toString()));
				component.appendChild(cValue);
							
				sendMail.appendChild(component);
				
				root.appendChild(sendMail);
			}
			
			//caseStream	
			if (Main.textStream != null && Main.textStream.getText().length() > 0 && Main.textStream.getText().equals("rtmp://a.rtmp.youtube.com/live2/xxxx-xxxx-xxxx-xxxx-xxxx") == false)
			{
				Element stream = document.createElement("caseStream");
				
				//Component
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JTextField"));
				component.appendChild(cType);
				
				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("textStream"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(Main.textStream.getText().toString()));
				component.appendChild(cValue);
							
				stream.appendChild(component);
				
				root.appendChild(stream);
			}
			
			//CaseMetadata
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("caseMetadata"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			if (VideoWeb.caseMetadata != null)
				cValue.appendChild(document.createTextNode(String.valueOf(VideoWeb.caseMetadata.isSelected())));
			else
				cValue.appendChild(document.createTextNode(String.valueOf(videoWebCaseMetadata)));
			component.appendChild(cValue);
			
			root.appendChild(component);	
			
			//CaseSubtitles
			//Component
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("JCheckBox"));
			component.appendChild(cType);
			
			//Name
			cName = document.createElement("Name");			
			cName.appendChild(document.createTextNode("caseSubtitles"));
			component.appendChild(cName);
			
			//Value
			cValue = document.createElement("Value");
			if (VideoWeb.caseSubtitles != null)
				cValue.appendChild(document.createTextNode(String.valueOf(VideoWeb.caseSubtitles.isSelected())));
			else
				cValue.appendChild(document.createTextNode(String.valueOf(videoWebCaseSubtitles)));
			component.appendChild(cValue);
			
			root.appendChild(component);	
			
			//Saving warning values	
			Element warning = document.createElement("Warning");
						
			if (Main.cutKeyframesIsDisplayed)
			{											
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("String"));
				component.appendChild(cType);

				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("cutKeyframesIsDisplayed"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(String.valueOf(Main.cutKeyframesIsDisplayed)));
				component.appendChild(cValue);

				warning.appendChild(component);
			}
			
			if (Main.rewrapKeyframesIsDisplayed)
			{											
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("String"));
				component.appendChild(cType);

				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("rewrapKeyframesIsDisplayed"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(String.valueOf(Main.rewrapKeyframesIsDisplayed)));
				component.appendChild(cValue);

				warning.appendChild(component);
			}
			
			if (Main.conformKeyframesIsDisplayed)
			{											
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("String"));
				component.appendChild(cType);

				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("conformKeyframesIsDisplayed"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(String.valueOf(Main.conformKeyframesIsDisplayed)));
				component.appendChild(cValue);

				warning.appendChild(component);				
			}
					
			Calendar calendar = Calendar.getInstance();
			int currentDayOfYear = calendar.get(Calendar.DAY_OF_YEAR);  
			
			//Launch count
			component = document.createElement("Component");
			
			//Type
			cType = document.createElement("Type");
			cType.appendChild(document.createTextNode("String"));
			component.appendChild(cType);
					
			//Name
			cName = document.createElement("Name");
			cName.appendChild(document.createTextNode("dayOfYear"));
			component.appendChild(cName);
			
			if (savedDayOfYear == 0 || currentDayOfYear - savedDayOfYear < 0 || currentDayOfYear - savedDayOfYear >= 1)
			{
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(String.valueOf(currentDayOfYear)));
				component.appendChild(cValue);
				
				Main.showDonateWindow = true;
			}
			else
			{
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(String.valueOf(savedDayOfYear)));
				component.appendChild(cValue);
			}
			
			warning.appendChild(component);
			
			root.appendChild(warning);
			
			//Saving donate account	
			Element account = document.createElement("Account");
						
			if (Donate.textMailDonate.getText().isEmpty() == false)
			{											
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JTextField"));
				component.appendChild(cType);

				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode("textMailDonate"));
				component.appendChild(cName);
				
				//Value
				cValue = document.createElement("Value");
				cValue.appendChild(document.createTextNode(Donate.textMailDonate.getText()));
				component.appendChild(cValue);

				account.appendChild(component);
				
				root.appendChild(account);
			}		
						
			if (Utils.getLanguage.equals(comboLanguage.getSelectedItem().toString()))
			{			
				modelIsSaving = true;
				
				Object selectedFunction = Main.comboFonctions.getSelectedItem();
				
				//Set Model before saving
				if (ManageFunctions.selectedFunctions != null)
				{
					Main.comboFonctions.setModel(new DefaultComboBoxModel(ManageFunctions.selectedFunctions));
				}
				else
					Main.comboFonctions.setModel(new DefaultComboBoxModel(Main.functionsList.toArray(new String[0])));
				
				if (selectedFunction != null)
					Main.comboFonctions.setSelectedItem(selectedFunction);
				
				modelIsSaving = false;
				
				//Saving functions values			
				Element functions = document.createElement("Functions");
							
				component = document.createElement("Component");
				
				//Component
				component = document.createElement("Component");
				
				//Type
				cType = document.createElement("Type");
				cType.appendChild(document.createTextNode("JComboBox"));
				component.appendChild(cType);
													
				//Name
				cName = document.createElement("Name");
				cName.appendChild(document.createTextNode(Main.comboFonctions.getName()));
				component.appendChild(cName);
				
				//Model
				ComboBoxModel<?> model = Main.comboFonctions.getModel();

				Element cModel = document.createElement("Model");

				for (int i = 0; i < model.getSize(); i++)
				{
				    Element item = document.createElement("Item");
				    item.appendChild(document.createTextNode(model.getElementAt(i).toString()));
				    cModel.appendChild(item);
				}

				component.appendChild(cModel);
				
				//Count
				cValue = document.createElement("ItemsCount");
				cValue.appendChild(document.createTextNode(String.valueOf(Main.functionsList.size())));
				component.appendChild(cValue);
	
				functions.appendChild(component);
						
				root.appendChild(functions);
			}
			
			// creation du fichier XML
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
			DOMSource domSource = new DOMSource(document);
			StreamResult streamResult = new StreamResult(Main.settingsXML);

			transformer.transform(domSource, streamResult);
			
		} catch (Exception e) {
			System.out.println(e);
		}
	}				
}

//Drag & Drop lblDestination
@SuppressWarnings("serial")
class OutputTransferHandler extends TransferHandler {

	public boolean canImport(JComponent comp, DataFlavor[] arg1) {
		
		for (int i = 0; i < arg1.length; i++) 
		{
			DataFlavor flavor = arg1[i];
			if (flavor.equals(DataFlavor.javaFileListFlavor))
			{
				if (comp.getName().equals("lblDestination1"))
				{
					if (Settings.lastUsedOutput1.isSelected() == false)
					{
						Settings.lblDestination1.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));					
						return true;
					}
					else
						return false;
				}
				else if (comp.getName().equals("lblDestination2"))
				{
					if (Settings.lastUsedOutput2.isSelected() == false)
					{
						Settings.lblDestination2.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));					
						return true;
					}
					else
						return false;
				}
				else if (comp.getName().equals("lblDestination3"))
				{
					if (Settings.lastUsedOutput3.isSelected() == false)
					{
						Settings.lblDestination3.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));					
						return true;
					}
					else
						return false;
				}
			}
		}
		return false;
	}

	public boolean importData(JComponent comp, Transferable t) {
		
		DataFlavor[] flavors = t.getTransferDataFlavors();
				
		for (int i = 0; i < flavors.length; i++) 
		{
			DataFlavor flavor = flavors[i];
			
			try {
				
				if (flavor.equals(DataFlavor.javaFileListFlavor))
				{
					List<?> l = (List<?>) t.getTransferData(DataFlavor.javaFileListFlavor);
					Iterator<?> iter = l.iterator();
					
					while (iter.hasNext())
					{						
						File file = (File) iter.next();
						
						//Montage du chemin UNC
						if (System.getProperty("os.name").contains("Windows") && file.toString().substring(0, 2).equals("\\\\"))
							file = Utils.UNCPath(file);
						
						if (file.getName().contains(".")) 
						{
							((JLabel) comp).setText(file.getParent());
						} 
						else 
						{
							((JLabel) comp).setText(file.getAbsolutePath());
						}

					}

					// Border
					Settings.lblDestination1.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 0));
					Settings.lblDestination2.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 0));
					Settings.lblDestination3.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 0));

					return true;
				}
			} catch (IOException | UnsupportedFlavorException ex) {
			}
		}
		return false;
	}
}