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

package shutterencoder.ui.videoplayer;

import java.awt.AWTEvent;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.DisplayMode;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import shutterencoder.functions.settings.ImageSequence;
import shutterencoder.functions.settings.InputAndOutput;
import shutterencoder.functions.settings.Timecode;
import shutterencoder.library.FFprobe;
import shutterencoder.library.Mediainfo;
import shutterencoder.library.Ncnn;
import shutterencoder.ui.handlers.ListFileTransferHandler;
import shutterencoder.ui.main.Main;
import shutterencoder.ui.main.UIController;
import shutterencoder.ui.others.RecordInputDevice;
import shutterencoder.ui.others.Settings;
import shutterencoder.ui.subtitling.SubtitlesTimeline;
import shutterencoder.ui.videoplayer.VideoPlayerMultiCuts.CutSegment;
import shutterencoder.utils.Utils;

public class VideoPlayerUI {
	
    //Player
	public static JPanel player;    
    private static JFrame fullscreenFrame = new JFrame();
    private static GraphicsDevice graphicsDevice;
    private static long fpsTime = 0;
    public static int fps = 0;
    public static boolean previewUpscale = false; 
    private static int displayCurrentFPS = 0;
    public static JLabel showScale;
    public static JComboBox<Object> comboPlayerQuality = new JComboBox<Object>(new String [] {"1:1", "1:2", "1:4", "auto"});
    static JLabel showFPS;
    public static JComboBox<String> comboAudioTrack;
    public static int playerMarkIn = 0;
    public static int playerMarkOut = 0;    
    public static double screenRefreshRate = 16.7; //Vsync in ms	
    public static boolean playerLoop = false;
    public static boolean frameIsComplete = false;
    public static final Object frameCompleteLock = new Object();
    public static boolean playerPlayVideo = true;
    public static boolean audioSetTimeIsRunning = false;
	public static boolean sliderChange = false;
	public static JLabel lblVolume;
	public static JSlider sliderVolume = new JSlider();
	public static JLabel lblPosition;
	public static JLabel lblDuration;
	private static JLabel lblMode;
	public static JComboBox<Object> comboMode = new JComboBox<Object>(new String [] {Main.language.getProperty("cutUpper"), Main.language.getProperty("splitMode")});
	public static JLabel lblSpeed;
	public static JSlider sliderSpeed;
	public static boolean playTransition = false;    
    public static boolean isPiping = false;
  	public static boolean mouseIsPressed = false;
	public static boolean fullscreenPlayer = false;
	private static Thread mouseClickThread;	
	public static double fileDuration = 0;
	public static double inputFramerateMS = 40.0f;
	public static double totalFrames;
		
	//Buttons & Checkboxes
	public static JTextField splitValue;
	private static JLabel lblSplitSec;
	public static JButton btnPrevious;
	public static boolean previousFrame = false;	
	public static JButton btnNext;
	public static JButton btnStop;
	public static JButton btnPlay;
	public static JButton btnMarkIn;
	public static JButton btnMarkOut;
	public static JButton btnGoToIn;
	public static JButton btnGoToOut;
	public static JButton btnEdit;
	public static JButton btnReset;
	private static JPanel panelForButtons;
	public static JCheckBox caseApplyCutToAll = new JCheckBox(Main.language.getProperty("caseApplyToAll"));
	public static JCheckBox caseShowThumbnails = new JCheckBox();
	public static JCheckBox caseShowWaveform = new JCheckBox();
	public static JCheckBox caseVuMeter = new JCheckBox();
	public static JCheckBox casePlaySound = new JCheckBox(Main.language.getProperty("casePlaySound"));;
	public static JCheckBox caseInternalTc;
		
	//Waveform
  	public static JLabel waveformContainer;
  	public static boolean waveformContainerHasMouse = false;
  	public static JScrollPane waveformScrollPane;
  	public static JPanel cursorHead;
  	public static JPanel cursorWaveform;
  	public static JPanel cursorCurrentFrame;
  	public static int waveformZoom = 1;
  	
	//Thumbnails
  	public static JLabel thumbnails = new JLabel();
		
	//grpIn
	public static JTextField caseInH;
	public static JTextField caseInM;
	public static JTextField caseInS;
	public static JTextField caseInF;
	
	//grpOut
	public static  JTextField caseOutH;
	public static  JTextField caseOutM;
	public static  JTextField caseOutS;
	public static  JTextField caseOutF;
	
	//Final time
	public static double offset = 0;
	public static int durationH = 0;
	public static int durationM = 0;
	public static int durationS = 0;
	public static int durationF = 0;
		
	//Frame by frame forward/backward
	public static boolean frameControl = false;
	public static boolean seekOnKeyFrames = false;	

	public static int MousePositionX;
	public static int MousePositionY;
	
	public VideoPlayerUI() {  	

		GraphicsConfiguration config = Main.frame.getGraphicsConfiguration();
		GraphicsDevice myScreen = config.getDevice();
		GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
		GraphicsDevice[] allScreens = env.getScreenDevices();
		
		int screenIndex = -1;
		for (int i = 0; i < allScreens.length; i++) {
		    if (allScreens[i].equals(myScreen))
		    {
		    	screenIndex = i;
		        break;
		    }	
		}

		DisplayMode dm = allScreens[screenIndex].getDisplayMode();
		
		graphicsDevice = allScreens[screenIndex];

	    int refreshRate = dm.getRefreshRate();
	    if (refreshRate == DisplayMode.REFRESH_RATE_UNKNOWN)
	    {
	    	screenRefreshRate = 16.666666;
	    }
	    else 
	    {
	    	screenRefreshRate = (double) 1000 / refreshRate;
	    } 						
		     		
		buttons();		
		sliders();	
		grpIn();
		grpOut();
		playerOptions();
						
		lblPosition = new JLabel();
		lblPosition.setHorizontalAlignment(SwingConstants.LEFT);
		lblPosition.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		lblPosition.setForeground(Utils.red);
		Main.frame.getContentPane().add(lblPosition);
		
		caseApplyCutToAll.setName("caseApplyCutToAll");	
		caseApplyCutToAll.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		caseApplyCutToAll.setSelected(false);
		caseApplyCutToAll.setSize(caseApplyCutToAll.getPreferredSize().width, 23);
		Main.frame.getContentPane().add(caseApplyCutToAll);
		
		caseApplyCutToAll.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				if (UIController.noVideoPlayer)
					return;
				
				if (caseApplyCutToAll.isSelected())
				{
					double timeIn = (Integer.parseInt(caseInH.getText()) * 3600 + Integer.parseInt(caseInM.getText()) * 60 + Integer.parseInt(caseInS.getText())) * FFprobe.accurateFPS + Integer.parseInt(caseInF.getText());
							
					InputAndOutput.savedInPoint = (double) Math.ceil(timeIn);	
					
					if (playerMarkOut < VideoPlayerUtils.waveformContainer.getWidth())
					{
						double totalOut = (Integer.parseInt(caseOutH.getText()) * 3600 + Integer.parseInt(caseOutM.getText()) * 60 + Integer.parseInt(caseOutS.getText())) * FFprobe.accurateFPS + Integer.parseInt(caseOutF.getText());
						double total = (totalFrames - totalOut); //Get how much frames to remove from totalFrames					
												
						InputAndOutput.savedOutPoint = total;					
					}
					
					if (caseInH.isVisible())
					{
						caseInH.setEnabled(false);
						caseInM.setEnabled(false);
						caseInS.setEnabled(false);
						caseInF.setEnabled(false);
					}
					if (caseOutH.isVisible())
					{
						caseOutH.setEnabled(false);
						caseOutM.setEnabled(false);
						caseOutS.setEnabled(false);
						caseOutF.setEnabled(false);
					}
				}
				else
				{
					InputAndOutput.savedInPoint = 0;		
					InputAndOutput.savedOutPoint = 0;
					
					if (caseInH.isVisible())
					{
						caseInH.setEnabled(true);
						caseInM.setEnabled(true);
						caseInS.setEnabled(true);
						caseInF.setEnabled(true);
					}
					if (caseOutH.isVisible())
					{
						caseOutH.setEnabled(true);
						caseOutM.setEnabled(true);
						caseOutS.setEnabled(true);
						caseOutF.setEnabled(true);
					}
				}
				
				waveformContainer.repaint();
			}
			
		});;
		
		lblDuration = new JLabel();
		lblDuration.setHorizontalAlignment(SwingConstants.RIGHT);
		lblDuration.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		lblDuration.setForeground(Utils.themeColor);
		Main.frame.getContentPane().add(lblDuration);
		        		 
		VideoPlayerUtils.setMedia();	
		
		VideoPlayerUtils.totalDuration();
							
		//Arrows control
		Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
					
	        public void eventDispatched(AWTEvent event)
	        {				        	
	        	KeyEvent e = (KeyEvent) event;
	        		        	
	        	if (Main.caseAddWatermark.isSelected())
	        	{
	        		if (e.getID() == KeyEvent.KEY_PRESSED)
	        		{          	  	
	        			boolean update = false;
	        			
						if (e.getKeyCode() == KeyEvent.VK_UP)
						{
							Main.logo.setLocation(Main.logo.getLocation().x, Main.logo.getLocation().y - 1);
							update = true;
						}
						
						if (e.getKeyCode() == KeyEvent.VK_DOWN)
						{
							Main.logo.setLocation(Main.logo.getLocation().x, Main.logo.getLocation().y + 1);
							update = true;
						}
						
						if (e.getKeyCode() == KeyEvent.VK_LEFT)
						{
							Main.logo.setLocation(Main.logo.getLocation().x - 1, Main.logo.getLocation().y);
							update = true;
						}
						
						if (e.getKeyCode() == KeyEvent.VK_RIGHT)
						{
							Main.logo.setLocation(Main.logo.getLocation().x + 1, Main.logo.getLocation().y);
							update = true;
						} 

						if (update)
						{
							Main.textWatermarkPosX.setText(String.valueOf(Integer.valueOf((int) Math.floor(Main.logo.getLocation().x * Main.playerRatio) ) ) );
							Main.textWatermarkPosY.setText(String.valueOf(Integer.valueOf((int) Math.floor(Main.logo.getLocation().y * Main.playerRatio) ) ) );  
							Main.logoLocX = Main.logo.getLocation().x;
							Main.logoLocY = Main.logo.getLocation().y;
							
							Main.watermarkPreset = null;
						}
	        		}
	        	}
	        	else
	        	{
					int mouseInPictureX = MouseInfo.getPointerInfo().getLocation().x - Main.frame.getLocation().x - Main.frameCropX;
					int mouseInPictureY = MouseInfo.getPointerInfo().getLocation().y - Main.frame.getLocation().y - Main.frameCropY;
									
		        	if (mouseInPictureX > 0 && mouseInPictureX < player.getWidth() && mouseInPictureY > 0 && mouseInPictureY < player.getHeight())
		        	{
		        		if (e.getID() == KeyEvent.KEY_PRESSED)
		        		{           	  
							if (e.getKeyCode() == KeyEvent.VK_SHIFT)
								Main.shift = true;
							
							if (e.getKeyCode() == KeyEvent.VK_ALT || e.getKeyCode() == KeyEvent.VK_ALT_GRAPH)
								Main.alt = true;
							
							if (e.getKeyCode() == KeyEvent.VK_CONTROL)
								Main.ctrl = true;
							
							if (e.getKeyCode() == KeyEvent.VK_UP)
							{
								Main.selection.setLocation(Main.selection.getLocation().x, Main.selection.getLocation().y - 1);
							}
							
							if (e.getKeyCode() == KeyEvent.VK_DOWN)
							{
								Main.selection.setLocation(Main.selection.getLocation().x, Main.selection.getLocation().y + 1);
							}
							
							if (e.getKeyCode() == KeyEvent.VK_LEFT)
							{
								Main.selection.setLocation(Main.selection.getLocation().x - 1, Main.selection.getLocation().y);
							}
							
							if (e.getKeyCode() == KeyEvent.VK_RIGHT)
							{
								Main.selection.setLocation(Main.selection.getLocation().x + 1, Main.selection.getLocation().y);
							}
							
							if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
							{
								Main.selection.setBounds(player.getWidth() / 4, player.getHeight() / 4, player.getWidth() / 2, player.getHeight() / 2);
								Main.anchorRight = Main.selection.getLocation().x + Main.selection.getWidth();
								Main.anchorBottom = Main.selection.getLocation().y + Main.selection.getHeight();	
							}	 
							
							VideoPlayerOverlay.checkSelection();
		        		}
		              
		        	}
		        	
		        	if (e.getID() == KeyEvent.KEY_RELEASED)
		        	{
		        		if (e.getKeyCode() == KeyEvent.VK_SHIFT)
		        			Main.shift = false;  
		        		
		        		if (e.getKeyCode() == KeyEvent.VK_ALT || e.getKeyCode() == KeyEvent.VK_ALT_GRAPH)
							Main.alt = false;
		        		
		        		if (e.getKeyCode() == KeyEvent.VK_CONTROL)
		        			Main.ctrl = false;
		        	}
	        	}
	        }

	    }, AWTEvent.KEY_EVENT_MASK);
    	
		KeyListener keyListener = new KeyListener(){

			@Override	
			public void keyTyped(KeyEvent e) {
			}

			@Override
			public void keyPressed(KeyEvent e) {
							
				 boolean isPlaying = VideoPlayerCore.playerIsPlaying();
				
				//Volume
				if (e.getKeyCode() == 109 || e.getKeyCode() == 107)
				{
					boolean resfreshSliderSpeed = false;
					
					//Volume up
					if (e.getKeyCode() == 107 && sliderSpeed.getValue() < 4)
					{
						sliderSpeed.setValue(sliderSpeed.getValue() + 1);
						resfreshSliderSpeed = true;
					}
					
					//Volume down
					if (e.getKeyCode() == 109 && sliderSpeed.getValue() > 0)
					{
						sliderSpeed.setValue(sliderSpeed.getValue() - 1);			
						resfreshSliderSpeed = true;
					}
					
					if (resfreshSliderSpeed)
					{
						if (sliderSpeed.getValue() == 0)
						{
							lblSpeed.setText("x0.25");
						}
						else if (sliderSpeed.getValue() == 1)
						{
							lblSpeed.setText("x0.5");
						}
						else if (sliderSpeed.getValue() == 2)
						{
							lblSpeed.setText("x1");
						}
						else if (sliderSpeed.getValue() == 3)
						{
							lblSpeed.setText("x1.5");
						}
						else if (sliderSpeed.getValue() == 4)
						{
							lblSpeed.setText("x2");
						}
						
						lblSpeed.setBounds(sliderSpeed.getX() - lblSpeed.getPreferredSize().width - 2, sliderSpeed.getY() + 2, lblSpeed.getPreferredSize().width, 16);
										
						if (VideoPlayerCore.playerCurrentFrame > 0)
						{
							frameIsComplete = false;
										
							VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
						}	
					}
				}
				
				
				if (e.getKeyCode() == KeyEvent.VK_K || e.getKeyCode() == KeyEvent.VK_SPACE)
				{
					e.consume();
					btnPlay.doClick();
				}

				if (e.isShiftDown())
				{				
					int key = e.getKeyCode();

					if (key >= KeyEvent.VK_NUMPAD0 && key <= KeyEvent.VK_NUMPAD9) {
					    e.consume();
					    previousFrame = true;

					    int digit = key - KeyEvent.VK_NUMPAD0;					   
					    
					    if (isPlaying)
					    	VideoPlayerCore.playerPause();
					    
					    VideoPlayerCore.playerSetTime((double) (totalFrames / 10) * digit);
					    
					    if (isPlaying)
					    	btnPlay.doClick();
					}
				}
				
				if (e.getKeyCode() == KeyEvent.VK_J)
				{
					previousFrame = true;
					VideoPlayerCore.playerPause();
					VideoPlayerCore.playerSetTime((double) (VideoPlayerCore.playerCurrentFrame - 10));
  				}
					
				if (e.getKeyCode() == KeyEvent.VK_L)
				{
					previousFrame = true;
					VideoPlayerCore.playerPause();
					VideoPlayerCore.playerSetTime((double) (VideoPlayerCore.playerCurrentFrame + 10));
				}
								
				if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false)
				{											
					if (e.getID() == KeyEvent.KEY_PRESSED)
	        		{           	  
						if (e.getKeyCode() == KeyEvent.VK_SHIFT)
							Main.shift = true;
						
						if (e.getKeyCode() == KeyEvent.VK_ALT)
							Main.alt = true;
	        		}
					
					if (e.getKeyCode() == KeyEvent.VK_HOME)
					{
						e.consume();
						VideoPlayerCore.playerSetTime(0);
					}
						
					if (e.getKeyCode() == KeyEvent.VK_END)
					{
						e.consume();
						VideoPlayerCore.playerSetTime((double) totalFrames - 1);
					}
					
					if (e.getKeyCode() == KeyEvent.VK_PAGE_UP)
					{
						previousFrame = true;
						btnGoToIn.doClick();
					}
					
					if (e.getKeyCode() == KeyEvent.VK_PAGE_DOWN )
					{
						previousFrame = true;
						btnGoToOut.doClick();
					}
					
					if (e.getKeyCode() == KeyEvent.VK_I)
					{
						if (e.isShiftDown())
						{						
							btnGoToIn.doClick();
						}
						else
						{							
							btnMarkIn.doClick();
						}
					}
										
					if (e.getKeyCode() == KeyEvent.VK_O)
					{
						if (e.isShiftDown())
						{
							btnGoToOut.doClick();
						}
						else
						{
							btnMarkOut.doClick();
						}
					}
					
					if (e.getKeyCode() == KeyEvent.VK_C && btnEdit.getName().equals("cut"))
					{
						btnEdit.doClick();
					}
					
					if (e.getKeyCode() == KeyEvent.VK_A && btnEdit.getName().equals("add"))
					{
						btnEdit.doClick();
					}
					
					if (e.getKeyCode() == KeyEvent.VK_R)
					{
						btnReset.doClick();
					}
					
					//Undo/Redo
					int menuKeyMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

					if (e.getKeyCode() == KeyEvent.VK_Z)
					{
					    boolean isMenuKeyPressed = (e.getModifiersEx() & menuKeyMask) != 0;
					    boolean isShiftPressed = e.isShiftDown();

					    if (isMenuKeyPressed && !isShiftPressed)
					    {
					        VideoPlayerMultiCuts.undoCut();
					    }
					    else if (isMenuKeyPressed && isShiftPressed)
					    {
					        VideoPlayerMultiCuts.redoCut();
					    }
					}
					
					if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE)
					{
						VideoPlayerMultiCuts.removeCurrentSegment();
					}
				}
				
				if (VideoPlayerCore.playerVideo != null)
				{					
					if (e.getKeyCode() == KeyEvent.VK_LEFT)
					{					
						if (e.isShiftDown())
						{
							previousFrame = true;
							
							if (isPlaying)
						    	VideoPlayerCore.playerPause();
							
							VideoPlayerCore.playerSetTime((double) VideoPlayerCore.playerCurrentFrame - Math.ceil(FFprobe.accurateFPS));

							if (isPlaying)
						    	btnPlay.doClick();
						}
						else if (Main.alt)
						{
							previousFrame = true;

							if (isPlaying)
						    	VideoPlayerCore.playerPause();
							
							VideoPlayerCore.playerSetTime((double) (VideoPlayerCore.playerCurrentFrame - Math.ceil(FFprobe.accurateFPS) * 10));

							if (isPlaying)
						    	btnPlay.doClick();
						}
						else
						{
							waveformContainer.requestFocus();
							btnPrevious.doClick();							
							waveformScrollPane.getHorizontalScrollBar().setValue(waveformScrollPane.getHorizontalScrollBar().getValue() + 10);
						}
	  				}
					
					if (e.getKeyCode() == KeyEvent.VK_RIGHT)
					{						
						if (e.isShiftDown())
						{
							previousFrame = true;

							if (isPlaying)
						    	VideoPlayerCore.playerPause();
							
							VideoPlayerCore.playerSetTime((double) VideoPlayerCore.playerCurrentFrame + Math.ceil(FFprobe.accurateFPS));

							if (isPlaying)
						    	btnPlay.doClick();
						}
						else if (Main.alt)
						{
							previousFrame = true;

							if (isPlaying)
						    	VideoPlayerCore.playerPause();
							
							VideoPlayerCore.playerSetTime((double) (VideoPlayerCore.playerCurrentFrame + Math.ceil(FFprobe.accurateFPS) * 10));

							if (isPlaying)
						    	btnPlay.doClick();
						}
						else
						{
							waveformContainer.requestFocus();
							btnNext.doClick();
							waveformScrollPane.getHorizontalScrollBar().setValue(waveformScrollPane.getHorizontalScrollBar().getValue() - 10);
						}
	  				}
					
					if (e.getKeyCode() == KeyEvent.VK_UP)
						btnGoToOut.doClick();	
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN)
						btnGoToIn.doClick();					
				}				
				      
			}

			@Override
			public void keyReleased(KeyEvent e) {			
				
				if (e.getID() == KeyEvent.KEY_RELEASED)
	        	{
					if (e.getKeyCode() == KeyEvent.VK_SHIFT)
						Main.shift = false;
					
					if (e.getKeyCode() == KeyEvent.VK_ALT)
						Main.alt = false;
	        	}
			}
			
		};
		
		for (Component c : Main.frame.getContentPane().getComponents())
		{
			c.addKeyListener(keyListener);
		}
		
		//IMPORTANT
		waveformContainer.addKeyListener(keyListener);
						
    	Main.frame.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
	}
	   
    public static void setPlayerButtons(boolean enable) {

		if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")))
		{
			waveformScrollPane.setVisible(true);
			cursorHead.setVisible(true);
			caseInH.setVisible(false);
			caseInM.setVisible(false);
			caseInS.setVisible(false);
			caseInF.setVisible(false);
			caseOutH.setVisible(false);
			caseOutM.setVisible(false);
			caseOutS.setVisible(false);
			caseOutF.setVisible(false);
			lblDuration.setVisible(false);
			
			if (Main.list.getSize() > 0)
			{
				lblPosition.setVisible(true);
			}
			else
				lblPosition.setVisible(false);
						
			lblVolume.setVisible(true);
			sliderVolume.setVisible(true);
			lblSpeed.setVisible(true);
			sliderSpeed.setVisible(true);
			lblMode.setVisible(false);
			comboMode.setVisible(false);
			splitValue.setVisible(false);
			lblSplitSec.setVisible(false);
			btnGoToIn.setVisible(false);
			btnMarkIn.setVisible(false);
			btnPlay.setVisible(true);
			btnPrevious.setVisible(true);
			btnNext.setVisible(true);
			btnStop.setVisible(true);
			btnMarkOut.setVisible(false);
			btnGoToOut.setVisible(false);
			btnEdit.setVisible(false);
			btnReset.setVisible(false);
			panelForButtons.setVisible(true);
			caseApplyCutToAll.setVisible(false);
			caseInternalTc.setVisible(false);
			caseShowThumbnails.setVisible(false);
			caseShowWaveform.setVisible(false);
			caseVuMeter.setVisible(true);
			casePlaySound.setVisible(true);
			showScale.setVisible(false);
			comboPlayerQuality.setVisible(true);
			comboAudioTrack.setVisible(false);
		}
		else if (fileDuration <= 40 || Settings.btnDisableVideoPlayer.isSelected() || Main.caseEnableSequence.isSelected() || enable == false) //Image or disableAll()
		{			
			waveformScrollPane.setVisible(false);
			cursorHead.setVisible(false);
			caseInH.setVisible(false);
			caseInM.setVisible(false);
			caseInS.setVisible(false);
			caseInF.setVisible(false);
			caseOutH.setVisible(false);
			caseOutM.setVisible(false);
			caseOutS.setVisible(false);
			caseOutF.setVisible(false);
			lblDuration.setVisible(false);
			lblPosition.setVisible(false);
			lblVolume.setVisible(false);
			sliderVolume.setVisible(false);
			lblSpeed.setVisible(false);
			sliderSpeed.setVisible(false);
			lblMode.setVisible(false);
			comboMode.setVisible(false);
			splitValue.setVisible(false);
			lblSplitSec.setVisible(false);
			btnGoToIn.setVisible(false);
			btnMarkIn.setVisible(false);
			
			if (Main.list.getSize() > 0 && VideoPlayerCore.videoPath != null && fullscreenPlayer == false && isPiping == false && Settings.btnDisableVideoPlayer.isSelected() == false)
			{
				showScale.setVisible(true);
			}
			else
				showScale.setVisible(false);
			
			comboPlayerQuality.setVisible(false);
			showFPS.setVisible(false);
						
			if (Main.caseEnableSequence.isSelected() && enable)
				btnPlay.setVisible(true);
			else
				btnPlay.setVisible(false);
			
			btnPrevious.setVisible(false);
			btnNext.setVisible(false);
			
			if (Main.caseEnableSequence.isSelected() && enable)
				btnStop.setVisible(true);
			else
				btnStop.setVisible(false);
			
			btnMarkOut.setVisible(false);
			btnGoToOut.setVisible(false);
			btnEdit.setVisible(false);
			btnReset.setVisible(false);
			
			if (ImageSequence.caseEnableSequence.isSelected() && enable)
			{
				panelForButtons.setVisible(true);
			}
			else
				panelForButtons.setVisible(false);
			
			caseApplyCutToAll.setVisible(false);
			caseInternalTc.setVisible(false);
			caseShowThumbnails.setVisible(false);
			caseShowWaveform.setVisible(false);
			caseVuMeter.setVisible(false);
			casePlaySound.setVisible(false);
			comboAudioTrack.setVisible(false);
			
			if (Main.caseEnableSequence.isSelected() && enable)
			{	
				Main.caseAddSubtitles.setEnabled(true);
			}
		}
		else if (Main.frame.getSize().width > 654)
		{	
			if (FFprobe.audioOnly)
			{
				Main.caseVideoFadeIn.setEnabled(false);
				Main.caseVideoFadeOut.setEnabled(false);
				
				caseShowThumbnails.setVisible(false);
			}
			else
			{
				Main.caseVideoFadeIn.setEnabled(true);
				if (Main.caseVideoFadeIn.isSelected())
					Main.spinnerVideoFadeIn.setEnabled(true);
				Main.caseVideoFadeOut.setEnabled(true);
				if (Main.caseVideoFadeOut.isSelected())
					Main.spinnerVideoFadeOut.setEnabled(true);
				
				caseShowThumbnails.setVisible(true);
			}
													
			caseInH.setVisible(true);
			caseInM.setVisible(true);
			caseInS.setVisible(true);
			caseInF.setVisible(true);
			caseOutH.setVisible(true);
			caseOutM.setVisible(true);
			caseOutS.setVisible(true);
			caseOutF.setVisible(true);
			
			if (Main.list.getSize() > 0)
			{
				lblDuration.setVisible(true);
				lblPosition.setVisible(true);
			}
			else
			{
				lblDuration.setVisible(false);
				lblPosition.setVisible(false);
			}
			
			if (Main.frame.getWidth() >= 1320)
			{
				lblVolume.setVisible(true);
				sliderVolume.setVisible(true);
				lblSpeed.setVisible(true);
				sliderSpeed.setVisible(true);
			}
			
			lblMode.setVisible(true);
			comboMode.setVisible(true);
			
			if (comboMode.getSelectedItem().equals(Main.language.getProperty("splitMode")) && VideoPlayerMultiCuts.cutSegments.size() == 0)
			{
				splitValue.setVisible(true);
				lblSplitSec.setVisible(true);
			}
			else
			{
				splitValue.setVisible(false);
				lblSplitSec.setVisible(false);
			}
			
			btnGoToIn.setVisible(true);
			btnMarkIn.setVisible(true);
			btnPlay.setVisible(true);
			btnPrevious.setVisible(true);
			btnNext.setVisible(true);
			btnStop.setVisible(true);
			btnMarkOut.setVisible(true);
			btnGoToOut.setVisible(true);
			btnEdit.setVisible(true);
			btnReset.setVisible(true);
			panelForButtons.setVisible(true);
			
			waveformScrollPane.setVisible(true);
			cursorHead.setVisible(true);
			
			if (Main.caseEnableSequence.isSelected())
			{
				caseApplyCutToAll.setVisible(false);
			}
			else
			{
				caseApplyCutToAll.setVisible(true);
				caseApplyCutToAll.setEnabled(true);
			}
			
			if (FFprobe.hasAudio)
			{
				caseShowWaveform.setVisible(true);
				caseVuMeter.setVisible(true);												
				casePlaySound.setVisible(true);		
				
				//Add Audio tracks
				comboAudioTrack.removeAllItems();
				if (FFprobe.channels > 1 && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio")) == false)
				{	
					for (int i = 0 ; i < FFprobe.channels ; i++)
					{
						comboAudioTrack.addItem(Main.language.getProperty("audio").toUpperCase().substring(0, 1) + "" + (i + 1));
					}
					comboAudioTrack.addItem("Mix");
					comboAudioTrack.setVisible(true);
				}
				else
					comboAudioTrack.setVisible(false);
			}
			else
			{
				caseShowWaveform.setVisible(false);
				caseVuMeter.setVisible(false);												
				casePlaySound.setVisible(false);
				comboAudioTrack.setVisible(false);
			}
			
			if (FFprobe.audioOnly || Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")))
			{
				caseInternalTc.setVisible(false);
				casePlaySound.setBounds(caseInternalTc.getX(), caseInternalTc.getY(), casePlaySound.getPreferredSize().width, 23);	
				
				showScale.setVisible(false);
				comboPlayerQuality.setVisible(false);
				showFPS.setVisible(false);
			}
			else
			{
				caseInternalTc.setVisible(true);
				caseInternalTc.setBounds(caseInH.getX() - 2, btnPrevious.getY() + btnPrevious.getHeight() + 6, caseInternalTc.getPreferredSize().width, 23);	
				casePlaySound.setBounds(caseInternalTc.getX() + caseInternalTc.getWidth() + 4, caseInternalTc.getY(), casePlaySound.getPreferredSize().width, 23);
								
				if (Main.list.getSize() > 0 && Settings.btnDisableVideoPlayer.isSelected() == false)
				{
					showScale.setVisible(true);
				}
				
				comboPlayerQuality.setVisible(true);
			}
			
			Main.caseAddSubtitles.setEnabled(true);
							
			//Timecode			
			if (Main.caseShowTimecode.isSelected() || caseInternalTc.isSelected())
			{
				if (FFprobe.timecode1.equals(""))
				{
					if (Main.caseShowTimecode.isSelected())
					{
						Main.caseShowTimecode.setSelected(false);
						Main.caseAddTimecode.doClick();
					}
					
					if (caseInternalTc.isSelected())
					{
						caseInternalTc.setSelected(false);
						offset = 0;
					}
				}
				else
				{
					if (Main.caseShowTimecode.isSelected())
					{
						Main.TC1.setEnabled(false);
						Main.TC2.setEnabled(false);
						Main.TC3.setEnabled(false);
						Main.TC4.setEnabled(false);
						Main.caseAddTimecode.setSelected(false);					
						player.add(Main.timecode);
						
						//Shutter.overImage need to be the last component added
						if (Main.caseEnableCrop.isSelected())
						{
							player.remove(Main.selection);
							player.remove(Main.overImage);
							player.add(Main.selection);
							player.add(Main.overImage);
						}
					}
					
					if (caseInternalTc.isSelected())
					{
						offset = Integer.valueOf(FFprobe.timecode1) * 3600 * FFprobe.accurateFPS
								+ Integer.valueOf(FFprobe.timecode2) * 60 * FFprobe.accurateFPS
								+ Integer.valueOf(FFprobe.timecode3) * FFprobe.accurateFPS
								+ Integer.valueOf(FFprobe.timecode4);				
					}
				}
			}
		}		
    }
    
	private void buttons() {		 
    	
		btnPrevious = new JButton("<");
		btnPrevious.setVisible(false);
		btnPrevious.setToolTipText("←");
		btnPrevious.setFont(new Font(Main.mainFont, Font.BOLD, 12));
		btnPrevious.setBackground(new Color(30,30,35, 0));
		btnPrevious.setBorder(null);
		Main.frame.getContentPane().add(btnPrevious);
				
		btnPrevious.addActionListener(new ActionListener(){
			
			int i = 0;
			
			@Override
			public void actionPerformed(ActionEvent e) {

				previousFrame = true;
				
				i ++;

				if (i <= 1)
				{
					Thread t = new Thread(new Runnable() {

						@Override
						public void run() {
									
							if (sliderSpeed.getValue() != 2)
							{
								sliderSpeed.setValue(2);
								lblSpeed.setText("x1");
								lblSpeed.setBounds(sliderSpeed.getX() - lblSpeed.getPreferredSize().width - 2, sliderSpeed.getY() + 2, lblSpeed.getPreferredSize().width, 16);
								VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame - 1);
							}
										
							frameControl = true;
														
							if (VideoPlayerCore.playerVideo != null)
							{										
								VideoPlayerCore.playerPause();

								frameIsComplete = false;
								
								if (seekOnKeyFrames && FFprobe.isRunning == false)
								{		
									//Clear the buffer
									if (VideoPlayerCore.bufferedFrames.size() > 0)
									{		
										VideoPlayerCore.bufferedFrames.clear();
										VideoPlayerCore.bufferCurrentFrame = 0;
										waveformContainer.repaint();
									}
									
									FFprobe.Keyframes(VideoPlayerCore.videoPath, (VideoPlayerCore.playerCurrentFrame - 2) * inputFramerateMS, false);
									try {
										FFprobe.threadFrameData.join();
									} catch (InterruptedException er) {
									    Thread.currentThread().interrupt();
									}
									
									if (FFprobe.keyFrame > 0)
									{
										//Allows fast seeking
										previousFrame = true;
										
										VideoPlayerCore.playerSetTime(FFprobe.keyFrame);
									}
								}
								else if (VideoPlayerCore.bufferedFrames.size() > 0)
								{
									VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame - 2);	
								}
								else
								{									
									VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame - 1);	
									
									//Wait setTime thread to finish	
									if (VideoPlayerCore.setTime != null)
									{
										try {
											VideoPlayerCore.setTime.join();
										} catch (InterruptedException ex) {
											ex.printStackTrace();
											Thread.currentThread().interrupt();
										}
									}
								}
								
							}	
							
							i = 0;
						}
						
					});
					t.start();
				}
			}	
			
		});
		
		btnNext = new JButton(">");
		btnNext.setVisible(false);
		btnNext.setToolTipText("→");
		btnNext.setFont(new Font(Main.mainFont, Font.BOLD, 12));	
		btnNext.setBackground(new Color(30,30,35, 0));
		btnNext.setBorder(null);
		Main.frame.getContentPane().add(btnNext);
		
		btnNext.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent e) {

				if (sliderSpeed.getValue() != 2)
				{
					sliderSpeed.setValue(2);
					lblSpeed.setText("x1");
					lblSpeed.setBounds(sliderSpeed.getX() - lblSpeed.getPreferredSize().width - 2, sliderSpeed.getY() + 2, lblSpeed.getPreferredSize().width, 16);
					VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame + 1);
				}
				
				if (VideoPlayerUtils.preview != null)
				{												
					VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
					
					//Wait setTime thread to finish	
					if (VideoPlayerCore.setTime != null)
					{
						try {
							VideoPlayerCore.setTime.join();
						} catch (InterruptedException ex) {
							ex.printStackTrace();
							Thread.currentThread().interrupt();
						}
					}
				}

				frameControl = true;
				
				if (VideoPlayerCore.playerVideo != null)
				{
					VideoPlayerCore.playerPause();
					
					if (seekOnKeyFrames && FFprobe.isRunning == false)
					{		
						//Clear the buffer
						if (VideoPlayerCore.bufferedFrames.size() > 0)
						{		
							VideoPlayerCore.bufferedFrames.clear();
							VideoPlayerCore.bufferCurrentFrame = 0;
							waveformContainer.repaint();
						}
						
						FFprobe.Keyframes(VideoPlayerCore.videoPath, (VideoPlayerCore.playerCurrentFrame + 1) * inputFramerateMS, true);
						try {
							FFprobe.threadFrameData.join();
						} catch (InterruptedException er) {
						    Thread.currentThread().interrupt();
						}
		
						if (FFprobe.keyFrame > 0)
						{	
							//Allows fast seeking
							previousFrame = true;
							
							VideoPlayerCore.playerSetTime(FFprobe.keyFrame);
						}
					}
					else
					{					
						//Allow to read 1 frame							
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame + 1);
					}
				}	
			}
			
		});
		
		btnPlay = new JButton(new FlatSVGIcon("resources/play.svg", 15, 15));
		btnPlay.setName("play");
		btnPlay.setVisible(false);
		btnPlay.setMargin(new Insets(0,0,0,0));		
		btnPlay.setBackground(new Color(30,30,35, 0));
		btnPlay.setBorder(null);
		Main.frame.getContentPane().add(btnPlay);
			
		btnPlay.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {

				//Wait setTime thread to finish
				if (VideoPlayerCore.setTime != null)
				{
					try {
						VideoPlayerCore.setTime.join();
					} catch (InterruptedException er) {
					    Thread.currentThread().interrupt();
					}	
				}
				
				if (btnPlay.getName().equals("pause"))
				{
					VideoPlayerCore.playerPause();					
					
					if (sliderSpeed.getValue() != 2)
					{						
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);	
					}		
					else
					{
						//IMPORTANT Sync to the correct timecode
						if (Timecode.isDropFrame() == false)
						{
							VideoPlayerUtils.getTimePoint(VideoPlayerCore.playerCurrentFrame); 
						}
					}					
				}
				else if (btnPlay.getName().equals("play"))
				{
					if (VideoPlayerCore.bufferedFrames.size() > 0 || VideoPlayerUtils.preview != null || previousFrame || Main.caseAddSubtitles.isSelected())
					{				
						if (VideoPlayerCore.bufferedFrames.size() > 0 || VideoPlayerUtils.preview != null)
						{	
							//Clear the buffer
							VideoPlayerCore.bufferedFrames.clear();
						}
						
						if (previousFrame)
						{
							//IMPORTANT enable GPU decoding after using btnPrevious
							previousFrame = false;
						}
						
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
					}
					
					//Loop the player
					if (VideoPlayerCore.playerCurrentFrame >= totalFrames - 1)
					{
						VideoPlayerCore.playerCurrentFrame = 0;
						VideoPlayerCore.playerSetTime(0);
						
						//Wait setTime thread to finish	
						if (VideoPlayerCore.setTime != null)
						{
							try {
								VideoPlayerCore.setTime.join();
							} catch (InterruptedException ex) {
								ex.printStackTrace();
								Thread.currentThread().interrupt();
							}
						}
		
						btnPlay.doClick();
					}
					
					frameControl = false;
					btnPlay.setIcon(new FlatSVGIcon("resources/pause.svg", 15, 15));
					btnPlay.setName("pause");
					
					if (VideoPlayerUtils.preview == null)
						playerLoop = true;
					
		            fpsTime = System.nanoTime();
		            displayCurrentFPS = 0;
				}
								
			}
			
		});
		
		btnStop = new JButton(new FlatSVGIcon("resources/stop.svg", 15, 15));		
		btnStop.setVisible(false);
		btnStop.setMargin(new Insets(0,0,0,0));	
		btnStop.setBackground(new Color(30,30,35, 0));
		btnStop.setBorder(null);
		Main.frame.getContentPane().add(btnStop);		
		
		btnStop.addActionListener(new ActionListener(){

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if (VideoPlayerCore.playerVideo != null)
				{				
					//Stop player
					if (VideoPlayerCore.playerIsPlaying())
					{
						btnPlay.doClick();
					}
					
					VideoPlayerCore.playerCurrentFrame = 0;
					
					long time = System.currentTimeMillis();
					
					if (VideoPlayerCore.playerVideo != null)
					{				
						VideoPlayerCore.playerStop();	
						
						do {
							try {
								Thread.sleep(1);
							} catch (InterruptedException e1) {};
							
							if (System.currentTimeMillis() - time > 5000)
								break;
							
						} while (VideoPlayerCore.playerVideo.isAlive());
												
						VideoPlayerCore.playerSetTime(0);						
					}
										
					resizeAll();

					VideoPlayerCore.playerPause();
										
					if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")))
						SubtitlesTimeline.actualSubOut = 0;	

					VideoPlayerCore.playerCurrentFrame = 0;		
					
					waveformScrollPane.getHorizontalScrollBar().setValue(0);
				}
				else if (fileDuration <= 40 || Main.caseEnableSequence.isSelected()) //Image
				{
					resizeAll();
				}
			}			
			
		});

		btnMarkIn = new JButton("[");
		btnMarkIn.setVisible(false);
		btnMarkIn.setToolTipText("I");
		btnMarkIn.setFont(new Font(Main.mainFont, Font.BOLD, 12));	
		btnMarkIn.setBackground(new Color(30,30,35, 0));
		btnMarkIn.setBorder(null);
		Main.frame.getContentPane().add(btnMarkIn);
		
		btnMarkIn.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
					
				if (UIController.noVideoPlayer)
					return;
				
				if (caseApplyCutToAll.isVisible() == false || caseApplyCutToAll.isSelected() == false)
				{
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
						VideoPlayerMultiCuts.saveCutState();
					
					if (VideoPlayerCore.bufferCurrentFrame > 0)
					{
						VideoPlayerUtils.updateGrpIn(VideoPlayerCore.bufferCurrentFrame);		
					}
					else
						VideoPlayerUtils.updateGrpIn(VideoPlayerCore.playerCurrentFrame);
					
					//In placed after Out: move Out to the end instead of leaving an empty (all dark) range
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() && markInFrame() >= markOutFrame())
					{
						VideoPlayerUtils.updateGrpOut(totalFrames);
					}
					
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false) //Trigger the correct marker inside setMarkers()
					{
						VideoPlayerCore.dragSegmentIndex = VideoPlayerCore.activeSegmentIndex;
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR));
					}
						
					VideoPlayerUtils.setMarkers();
					
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false) //Back to default
					{
						VideoPlayerCore.dragSegmentIndex = -1;
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
					}
					
					Main.timecode.repaint();
					
					//FileList
					VideoPlayerUtils.setFileList();
					
					VideoPlayerMultiCuts.updateCurrentSegment();
				}
			}
			
		});
		
		btnGoToIn = new JButton("[<");
		btnGoToIn.setVisible(false);
		btnGoToIn.setToolTipText("⇧+I");
		btnGoToIn.setMargin(new Insets(0,0,0,0));
		btnGoToIn.setFont(new Font(Main.mainFont, Font.BOLD, 12));	
		btnGoToIn.setBackground(new Color(30,30,35, 0));
		btnGoToIn.setBorder(null);
		Main.frame.getContentPane().add(btnGoToIn);
		
		btnGoToIn.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {		

				playTransition = true;
				
				//Clear the buffer
				if (VideoPlayerCore.bufferedFrames.size() > 0)
				{		
					VideoPlayerCore.bufferedFrames.clear();
					VideoPlayerCore.bufferCurrentFrame = 0;
				}
				
				if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
				{
					double previousSegment = 0;
					for (VideoPlayerMultiCuts.CutSegment seg : VideoPlayerMultiCuts.cutSegments)
		            {
						double inputMark = VideoPlayerMultiCuts.getSegmentTime(seg.inH, seg.inM, seg.inS, seg.inF);
		                double outputMark = VideoPlayerMultiCuts.getSegmentTime(seg.outH, seg.outM, seg.outS, seg.outF);

		                if (VideoPlayerCore.playerCurrentFrame == inputMark) //Get previous segment
		                {
		                	if (seg.index > 0)
		                	{
		                		VideoPlayerMultiCuts.CutSegment activeSegment = VideoPlayerMultiCuts.cutSegments.get(seg.index - 1);
		                		outputMark = VideoPlayerMultiCuts.getSegmentTime(activeSegment.outH, activeSegment.outM, activeSegment.outS, activeSegment.outF);
		                		
		                		VideoPlayerCore.playerCurrentFrame = outputMark - 1;
		                		previousSegment = 0;
		                		break;
		                	}
		                }
		                else if (VideoPlayerCore.playerCurrentFrame >= inputMark && VideoPlayerCore.playerCurrentFrame < outputMark) //Current segment
		                {
		                	VideoPlayerCore.playerCurrentFrame = inputMark;
		                	previousSegment = 0;
					        break;
		                }
		                else if (VideoPlayerCore.playerCurrentFrame >= outputMark)
		                {
		                	previousSegment = outputMark - 1;
		                } 
		            }
					
					if (previousSegment != 0)
					{
						VideoPlayerCore.playerCurrentFrame = previousSegment;
					}
				}
				else
				{	
					VideoPlayerCore.playerCurrentFrame = (Integer.parseInt(caseInH.getText()) * 3600 + Integer.parseInt(caseInM.getText()) * 60 + Integer.parseInt(caseInS.getText())) * VideoPlayerUtils.getFPS() + Integer.parseInt(caseInF.getText());
				
					//NTSC framerate
					VideoPlayerCore.playerCurrentFrame = Timecode.getNTSCtimecode(VideoPlayerCore.playerCurrentFrame);
					VideoPlayerCore.playerCurrentFrame = Timecode.getDropFrameTimecode(VideoPlayerCore.playerCurrentFrame);
				}
				
				//Allows fast seeking
				previousFrame = true;
				
				VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
			}
			
		});
		
		btnMarkOut = new JButton("]");
		btnMarkOut.setVisible(false);
		btnMarkOut.setToolTipText("O");
		btnMarkOut.setFont(new Font(Main.mainFont, Font.BOLD, 12));		
		btnMarkOut.setBackground(new Color(30,30,35, 0));
		btnMarkOut.setBorder(null);
		Main.frame.getContentPane().add(btnMarkOut);
		
		btnMarkOut.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {

				if (UIController.noVideoPlayer)
					return;
				
				if (caseApplyCutToAll.isVisible() == false || caseApplyCutToAll.isSelected() == false)
				{
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
						VideoPlayerMultiCuts.saveCutState();
					
					if (VideoPlayerCore.bufferCurrentFrame > 0)
					{
						VideoPlayerUtils.updateGrpOut(VideoPlayerCore.bufferCurrentFrame + 1);		
					}
					else
						VideoPlayerUtils.updateGrpOut(VideoPlayerCore.playerCurrentFrame + 1);	
					
					//Out placed before In: move In to the start instead of leaving an empty (all dark) range
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() && markOutFrame() <= markInFrame())
					{
						VideoPlayerUtils.updateGrpIn(0);
					}
					
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false) //Trigger the correct marker inside setMarkers()
					{
						VideoPlayerCore.dragSegmentIndex = VideoPlayerCore.activeSegmentIndex;
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
					}
						
					VideoPlayerUtils.setMarkers();
					
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false) //Back to default
					{
						VideoPlayerCore.dragSegmentIndex = -1;
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
					}
					
					Main.timecode.repaint();

					//FileList
					VideoPlayerUtils.setFileList();
					
					VideoPlayerMultiCuts.updateCurrentSegment();
				}
			}
			
		});
				
		btnGoToOut = new JButton(">]");
		btnGoToOut.setVisible(false);
		btnGoToOut.setToolTipText("⇧+O");
		btnGoToOut.setMargin(new Insets(0,0,0,0));
		btnGoToOut.setFont(new Font(Main.mainFont, Font.BOLD, 12));			
		btnGoToOut.setBackground(new Color(30,30,35, 0));
		btnGoToOut.setBorder(null);
		Main.frame.getContentPane().add(btnGoToOut);
		
		btnGoToOut.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {

				//Clear the buffer
				if (VideoPlayerCore.bufferedFrames.size() > 0)
				{		
					VideoPlayerCore.bufferedFrames.clear();
					VideoPlayerCore.bufferCurrentFrame = 0;
				}
				
				if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
				{
					for (VideoPlayerMultiCuts.CutSegment seg : VideoPlayerMultiCuts.cutSegments)
		            {
						double inputMark = VideoPlayerMultiCuts.getSegmentTime(seg.inH, seg.inM, seg.inS, seg.inF);
		                double outputMark = VideoPlayerMultiCuts.getSegmentTime(seg.outH, seg.outM, seg.outS, seg.outF);
		                		                
		                if (VideoPlayerCore.playerCurrentFrame == outputMark - 1) //Get next segment
		                {
		                	if (seg.index + 2 <= VideoPlayerMultiCuts.cutSegments.size())
		                	{
		                		VideoPlayerMultiCuts.CutSegment activeSegment = VideoPlayerMultiCuts.cutSegments.get(seg.index + 1);
		                		inputMark = VideoPlayerMultiCuts.getSegmentTime(activeSegment.inH, activeSegment.inM, activeSegment.inS, activeSegment.inF);
		                		
		                		VideoPlayerCore.playerCurrentFrame = inputMark;
		                		VideoPlayerCore.activeSegmentIndex ++;
		                		break;
		                	}
		                }
		                else if (VideoPlayerCore.playerCurrentFrame >= inputMark && VideoPlayerCore.playerCurrentFrame < outputMark) //Current segment
		                {
		                	VideoPlayerCore.playerCurrentFrame = outputMark - 1;
					        break;
		                }
		                else if (VideoPlayerCore.playerCurrentFrame < inputMark)
		                {
		                	VideoPlayerCore.playerCurrentFrame = inputMark;
					        break;
		                }
		            }
				}
				else
				{
					VideoPlayerCore.playerCurrentFrame = (Integer.parseInt(caseOutH.getText()) * 3600 + Integer.parseInt(caseOutM.getText()) * 60 + Integer.parseInt(caseOutS.getText())) * VideoPlayerUtils.getFPS() + Integer.parseInt(caseOutF.getText())  - 1;
	
					//NTSC framerate
					VideoPlayerCore.playerCurrentFrame = Timecode.getNTSCtimecode(VideoPlayerCore.playerCurrentFrame);
					VideoPlayerCore.playerCurrentFrame = Timecode.getDropFrameTimecode(VideoPlayerCore.playerCurrentFrame);
				}
				
				//Allows fast seeking
				previousFrame = true;
				
				VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
			}
			
		});
   
		btnEdit = new JButton(new FlatSVGIcon("resources/cut.svg", 15, 15));
		btnEdit.setVisible(false);
		btnEdit.setName("cut");
		btnEdit.setToolTipText("C");
		btnEdit.setMargin(new Insets(0,0,0,0));		
		btnEdit.setBackground(new Color(30,30,35, 0));
		btnEdit.setBorder(null);
		Main.frame.getContentPane().add(btnEdit);
		
		btnEdit.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
					
				if (UIController.noVideoPlayer)
					return;
				
				if (caseApplyCutToAll.isSelected() == false)
				{
					VideoPlayerMultiCuts.editCurrentSegment();
					
					updateCutMode();
					updateIconsPositions();
				}
			}
			
		});
				
		btnReset = new JButton(new FlatSVGIcon("resources/reset.svg", 15, 15));
		btnReset.setVisible(false);
		btnReset.setToolTipText(Main.language.getProperty("btnReset") + Main.language.getProperty("colon") + " R");
		btnReset.setMargin(new Insets(0,0,0,0));		
		btnReset.setBackground(new Color(30,30,35, 0));
		btnReset.setBorder(null);
		Main.frame.getContentPane().add(btnReset);
		
		btnReset.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
					
				if (UIController.noVideoPlayer)
					return;
				
				if (caseApplyCutToAll.isSelected() == false)
				{
					if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
					{
						VideoPlayerMultiCuts.saveCutState();						
						VideoPlayerMultiCuts.redoStack.clear();
					}
					
					VideoPlayerUtils.updateGrpIn(0);
					VideoPlayerUtils.updateGrpOut(totalFrames);
					
					playerMarkIn = 0;
					playerMarkOut = waveformContainer.getWidth();
					
					VideoPlayerCore.activeSegmentIndex = -1;
					VideoPlayerMultiCuts.cutSegments.clear();
					
					waveformContainer.repaint();			
	
					//FileList
					VideoPlayerUtils.setFileList();
					
					caseApplyCutToAll.setEnabled(true);
					
					resizeAll();
				}
			}
			
		});
		
		panelForButtons = new JPanel() {
		
				@Override
				public void paintComponent(Graphics g) {
					
					Graphics2D g2d = (Graphics2D) g;
												
					g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			        
					g2d.setColor(Utils.c42);					
					g2d.fillRoundRect(0, 0, this.getWidth(), 21, 15, 15);
					
					g2d.setColor(Utils.c50);
					g2d.drawRoundRect(0, 0, this.getWidth() - 1, 20, 15, 15);
									
					g2d.setColor(new Color(25,25,25));
					g2d.drawLine(this.getWidth() / 2, 5, this.getWidth() / 2, this.getHeight() - 6);
				}
				
		};
		panelForButtons.setVisible(false);
		Main.frame.getContentPane().add(panelForButtons);

		showFPS = new JLabel("25 fps");
		showFPS.setVisible(false);
		showFPS.setFont(new Font(Main.mainFont, Font.BOLD, 12));
		showFPS.setHorizontalAlignment(SwingConstants.RIGHT);
		Main.frame.getContentPane().add(showFPS);
		
		comboPlayerQuality.setName("comboPlayerQuality");
		comboPlayerQuality.setVisible(false);
		comboPlayerQuality.setFont(new Font(Main.mainFont, Font.PLAIN, 11));
		comboPlayerQuality.setMaximumRowCount(4);
		comboPlayerQuality.setSize(50, 16);
		Main.frame.getContentPane().add(comboPlayerQuality);
		
		comboPlayerQuality.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); //Use VideoPlayer.resizeAll and reload the frame	
			}
			
		});
		
		showScale = new JLabel("1920x1080");
		showScale.setVisible(false);
		showScale.setEnabled(false);
		showScale.setFont(new Font(Main.mainFont, Font.BOLD, 12));
		showScale.setHorizontalAlignment(SwingConstants.LEFT);
		Main.frame.getContentPane().add(showScale);
		
		comboAudioTrack = new JComboBox<String>(new String[] { (Main.language.getProperty("audio").toUpperCase().substring(0, 1) + "1") });
		comboAudioTrack.setName("comboAudioTrack");
		comboAudioTrack.setOpaque(false);
		comboAudioTrack.setVisible(false);
		comboAudioTrack.setEditable(false);
		comboAudioTrack.putClientProperty("FlatLaf.style", "borderWidth: 0; focusWidth: 0;");
		comboAudioTrack.setBackground(new Color(comboAudioTrack.getBackground().getRed(),comboAudioTrack.getBackground().getGreen(),comboAudioTrack.getBackground().getBlue(), 100));	
		comboAudioTrack.setFont(new Font(Main.mainFont, Font.PLAIN, 11));
		comboAudioTrack.setMaximumRowCount(16);		

		comboAudioTrack.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
			
				VideoPlayerUtils.generateWaveform(true);
				VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); //Use VideoPlayer.resizeAll and reload the frame	
			}
			
		});		
	}
	
	private synchronized void setBtnEdit(double time) {

		try {
			if (waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR)) || waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR)))
				return;
			
			double inputMark = 0;
			double outputMark = 0;
			
	        if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false && VideoPlayerCore.activeSegmentIndex != -1)
	        {
		        CutSegment seg = VideoPlayerMultiCuts.cutSegments.get(VideoPlayerCore.activeSegmentIndex);
		        
		        inputMark = VideoPlayerMultiCuts.getSegmentTime(seg.inH, seg.inM, seg.inS, seg.inF);
		        outputMark = VideoPlayerMultiCuts.getSegmentTime(seg.outH, seg.outM, seg.outS, seg.outF);
	        }
	        else
	        {
	    		inputMark = VideoPlayerMultiCuts.getSegmentTime(Integer.parseInt(caseInH.getText()), Integer.parseInt(caseInM.getText()), Integer.parseInt(caseInS.getText()), Integer.parseInt(caseInF.getText()));
	            outputMark = VideoPlayerMultiCuts.getSegmentTime(Integer.parseInt(caseOutH.getText()), Integer.parseInt(caseOutM.getText()), Integer.parseInt(caseOutS.getText()), Integer.parseInt(caseOutF.getText()));         
	        }
	        
	        if (time >= inputMark && time < outputMark)
	        {
	        	btnEdit.setIcon(new FlatSVGIcon("resources/cut.svg", 15, 15));
	        	btnEdit.setName("cut");
	    		btnEdit.setToolTipText("C");
	        }
	        else
	        {	                    	
	    		btnEdit.setIcon(new FlatSVGIcon("resources/add.svg", 15, 15));
	    		btnEdit.setName("add");
	    		btnEdit.setToolTipText("A");
	        }
		}
        catch (Exception ignored) {}
	}
	
	public static void player() {		

		player = new JPanel() {

		    // Cached resources
		    private int cachedWidth = -1;
		    private int cachedHeight = -1;

		    private Font cachedFontPlain;
		    private Font cachedFontItalic;
		    private Font cachedFontBold;
		    private Font cachedFontItalicBold;
		    private int cachedFontHeight = -1;
		    
		    private final Color colorC1 = new Color(200, 200, 200);
		    private final Color colorC2 = new Color(255, 255, 255);
		    private TexturePaint checkerPaint;
		    
		    private BufferedImage mask;
		    private int lastW, lastH;

		    @Override
		    protected void paintComponent(Graphics g) {

		        super.paintComponent(g);

		        int w = getWidth();
		        int h = getHeight();
		        
		        // Values for rounded mask
		        if (w != lastW || h != lastH) {
		            roundedMask(w, h);
		            lastW = w;
		            lastH = h;
		        }

		        if (w <= 0 || h <= 0) return;

		        Graphics2D g2 = (Graphics2D) g;

		        // Recreate cached images only on resize
		        if (w != cachedWidth || h != cachedHeight) {
		            cachedWidth  = w;
		            cachedHeight = h;
		        }

		        // Draw into buffer
		        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
		        g2.setRenderingHint(RenderingHints.KEY_RENDERING,       RenderingHints.VALUE_RENDER_SPEED);
		        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,   RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		        // Checkerboard drawn into buffer, not directly to screen
		        if (FFprobe.hasAlpha)
		            drawCheckerboard(g2);

		        g2.setColor(Color.BLACK);
		        
		        // Frame display
		        if (VideoPlayerCore.frameVideo == null
		        || Main.list.getSize() == 0
		        || (Main.btnStart.getText().equals(Main.language.getProperty("btnPauseFunction"))
		        && Main.caseDisplay.isSelected() == false))
		        {
		            g2.fillRect(0, 0, w, h);
		        }
		        else
		        {		
		            g2.drawImage(VideoPlayerCore.frameVideo, 0, 0, w, h, this);

		            if (VideoPlayerCore.playerIsPlaying()) //Handled directly from setTime
		            {
		            	cursorCurrentFrame.setLocation((int) Math.floor((double) (waveformContainer.getWidth() * Timecode.setNTSCtimecode(VideoPlayerCore.playerCurrentFrame)) / totalFrames), 0);
		            	
		            	//Allows to color the current segment
		            	VideoPlayerMultiCuts.updateCurrentSegment();
		            }
		        }
		        
		        // Mask display
		        if (fullscreenPlayer == false) {
		            g2.drawImage(mask, 0, 0, null);
		        }

		        // FPS display
		        if (FFprobe.audioOnly == false && fileDuration > 40 && Main.caseEnableSequence.isSelected() == false)
		        {
		            if (System.nanoTime() - fpsTime >= 1_000_000_000L) {
		                displayCurrentFPS = fps;
		                fpsTime = System.nanoTime();
		                fps = 0;
		            }

		            if (displayCurrentFPS > 5
                    && playerLoop
                    && sliderSpeed.getValue() == 2
                    && fullscreenPlayer == false
                    && mouseIsPressed == false
                    && Main.inputDeviceIsRunning == false)
		            {
		                showFPS.setVisible(true);
		                if ((double) displayCurrentFPS >= FFprobe.currentFPS)
		                {
		                    showFPS.setForeground(Color.GREEN);
		                    String[] fpsParts = String.valueOf(FFprobe.currentFPS).split("\\.");
		                    showFPS.setText(
		                        (fpsParts[1].equals("0")
		                            ? fpsParts[0]
		                            : String.valueOf(FFprobe.currentFPS))
		                        + " " + Main.language.getProperty("fps")
		                    );
		                }
		                else
		                {
		                    showFPS.setForeground(Color.RED);
		                    showFPS.setText(displayCurrentFPS + " " + Main.language.getProperty("fps"));
		                }
		            }
		            else
		            {
		                showFPS.setVisible(false);
		            }
		        }

		        // Preview upscale label
		        if (previewUpscale && VideoPlayerCore.frameVideo != null && VideoPlayerUtils.preview != null && fileDuration > 40)
		        {
		            Font f = getCachedFont(Font.ITALIC, h);
		            g2.setFont(f);
		            FontMetrics metrics = g2.getFontMetrics(f);
		            String label = Main.language.getProperty("preview");
		            int x = (w - metrics.stringWidth(label)) / 2;
		            int y = h - (h / 24);
		            g2.setColor(Color.WHITE);
		            g2.drawString(label, x, y);
		        }

		        // Subtitles
		        if (SubtitlesTimeline.frame != null && SubtitlesTimeline.frame.isVisible() && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")))
		        {
		            SubtitlesTimeline.refreshData();		            
		            String rawSub = SubtitlesTimeline.txtSubtitles.getText();
		            
	                if (rawSub != null && !rawSub.isEmpty())
	                {
			            String[] text = SubtitlesTimeline.txtSubtitles.getText().split("\\r?\\n");
	
			            Font firstFont = getFontForLine(text[0], h);
			            g2.setFont(firstFont);
			            String firstLine = stripTags(text[0]);
	
			            FontMetrics metrics = g2.getFontMetrics(firstFont);
			            int x = (w - metrics.stringWidth(firstLine)) / 2;
			            int y;
	
			            if (text.length > 1 && text[1].length() > 0) {
			                y = h - (int) (h / 9.5);
			                drawSubtitleString(g2, firstLine, x, y);
	
			                Font secondFont = getFontForLine(text[1], h);
			                g2.setFont(secondFont);
			                String secondLine = stripTags(text[1]);
			                FontMetrics metrics2 = g2.getFontMetrics(secondFont);
			                x = (w - metrics2.stringWidth(secondLine)) / 2;
			                y = h - (h / 24);
			                drawSubtitleString(g2, secondLine, x, y);
			            } else if (firstLine.length() > 0) {
			                y = h - (h / 24);
			                drawSubtitleString(g2, firstLine, x, y);
			            }
	                }
		        }
		    }
		    
		    /** Mask for rounded borders */
		    private void roundedMask(int w, int h) {
		        mask = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		        Graphics2D g2 = mask.createGraphics();

		        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
		        g2.setRenderingHint(RenderingHints.KEY_RENDERING,       RenderingHints.VALUE_RENDER_QUALITY);
		        
		        g2.setColor(Utils.background); 
		        g2.fillRect(0, 0, w, h);
		        
		        g2.setComposite(AlphaComposite.Clear);
		        g2.fillRoundRect(0, 0, w, h, 10, 10);
		        
		        g2.dispose();
		    }

		    /** Draws a subtitle string with a 1px black outline then white fill. */
		    private void drawSubtitleString(Graphics2D g2, String text, int x, int y) {
		        g2.setColor(Color.BLACK);
		        g2.drawString(text, x - 1, y - 1);
		        g2.drawString(text, x - 1, y + 1);
		        g2.drawString(text, x + 1, y - 1);
		        g2.drawString(text, x + 1, y + 1);
		        g2.setColor(Color.WHITE);
		        g2.drawString(text, x, y);
		    }

		    /** Strips basic HTML italic/bold tags from a subtitle line. */
		    private String stripTags(String line) {
		        return line.replace("<i>", "").replace("</i>", "")
		                   .replace("<b>", "").replace("</b>", "");
		    }

		    /** Returns the appropriate cached font for a subtitle line based on its tags. */
		    private Font getFontForLine(String line, int panelHeight) {
		        boolean italic = line.contains("i>");
		        boolean bold   = line.contains("b>");
		        if (italic && bold) return getCachedFont(Font.ITALIC | Font.BOLD, panelHeight);
		        if (italic)         return getCachedFont(Font.ITALIC,             panelHeight);
		        if (bold)           return getCachedFont(Font.BOLD,               panelHeight);
		        return                     getCachedFont(Font.PLAIN,              panelHeight);
		    }

		    /** Returns a cached Font, rebuilding only when panel height changes. */
		    private Font getCachedFont(int style, int panelHeight) {
		        int size = (int) Math.floor(panelHeight / 16.0);
		        if (size != cachedFontHeight) {
		            cachedFontHeight  = size;
		            cachedFontPlain    = new Font("SansSerif", Font.PLAIN,              size);
		            cachedFontItalic   = new Font("SansSerif", Font.ITALIC,             size);
		            cachedFontBold     = new Font("SansSerif", Font.BOLD,               size);
		            cachedFontItalicBold = new Font("SansSerif", Font.ITALIC | Font.BOLD, size);
		        }
		        switch (style) {
		            case Font.ITALIC:             return cachedFontItalic;
		            case Font.BOLD:               return cachedFontBold;
		            case Font.ITALIC | Font.BOLD: return cachedFontItalicBold;
		            default:                      return cachedFontPlain;
		        }
		    }

		    /** Draws a grey/white checkerboard pattern to indicate transparency. */
		    private void drawCheckerboard(Graphics2D g2) {
		    	if (checkerPaint == null) {
	                BufferedImage anchor = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
	                Graphics2D gr = anchor.createGraphics();
	                gr.setColor(colorC1); gr.fillRect(0, 0, 8, 8); gr.fillRect(8, 8, 8, 8);
	                gr.setColor(colorC2); gr.fillRect(8, 0, 8, 8); gr.fillRect(0, 8, 8, 8);
	                gr.dispose();
	                checkerPaint = new TexturePaint(anchor, new Rectangle(0, 0, 16, 16));
	            }
	            g2.setPaint(checkerPaint);
	            g2.fillRect(0, 0, getWidth(), getHeight());
		    }
		};

        // Drag & Drop
 		player.setTransferHandler(new ListFileTransferHandler());
        
 		player.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
				if (e.getClickCount() == 2)
				{					
					toggleFullscreen();
				}
			}

			@Override
			public void mouseEntered(MouseEvent arg0) {
			}

			@Override
			public void mouseExited(MouseEvent arg0) {
			}

			@Override
			public void mousePressed(MouseEvent arg0) {		
				
				if (fullscreenPlayer && isPiping == false)
				{
					mouseIsPressed = true;
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				
				if (fullscreenPlayer && isPiping == false)
				{					
					if (e.getClickCount() < 2)
					{						
						mouseClickThread = new Thread(new Runnable() {
	
							@Override
							public void run() {

								try {
									
									//Wait to check simple or double click
									Thread.sleep(500);
									
									mouseIsPressed = false;
									
									sliderChange = false;								
									
									//Wait setTime thread to finish	
									if (VideoPlayerCore.setTime != null)
									{
										try {
											VideoPlayerCore.setTime.join();
										} catch (InterruptedException ex) {
											ex.printStackTrace();
											Thread.currentThread().interrupt();
										}
									}
									
									//Reload the frame to apply bicubic filter									
									VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
									
								} catch (InterruptedException e) {}
							}
							
						});
						mouseClickThread.start();	
					}
					else
					{
						if (mouseClickThread != null && mouseClickThread.isAlive())
						{
							mouseClickThread.interrupt();
						}
					}
				}
			}
 			
 		});

 		player.addMouseMotionListener(new MouseMotionListener() {

			@Override
			public void mouseDragged(MouseEvent e) {
				
				if (fullscreenPlayer && isPiping == false)
				{					
					double value = (double) totalFrames * e.getX() / player.getWidth();
					
					sliderChange = true;					
					cursorWaveform.setLocation(e.getX(), cursorWaveform.getLocation().y);
					cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
					
					if (value < totalFrames)
						VideoPlayerCore.playerSetTime(value);
				}
			}

			@Override
			public void mouseMoved(MouseEvent arg0) {
			}
 			
 		});
 		
 		player.setOpaque(false);
		player.setLayout(null);
		player.setBackground(Color.BLACK);
		Main.frame.getContentPane().add(player);		
	}
	
	public static void toggleFullscreen() {
				
		//Avoid glitch when resizing while playing
		if (VideoPlayerCore.playerIsPlaying())
			playerLoop = false;
		
		Main.windowDrag = true;
		
		if (fullscreenPlayer == false)
	    {			
			fullscreenPlayer = true;

			fullscreenFrame.getContentPane().setLayout(null);
	        fullscreenFrame.setFocusableWindowState(true);	   
	        fullscreenFrame.getContentPane().setBackground(Color.BLACK);
	        
	        if (VideoPlayerCore.videoPath != null)
	        	fullscreenFrame.setTitle(new File(VideoPlayerCore.videoPath).getName());		
	        
	        fullscreenFrame.setUndecorated(true);
	        fullscreenFrame.add(player);
	        
	        Main.frame.setVisible(false);
	        graphicsDevice.setFullScreenWindow(fullscreenFrame);
	        	        
	        fullscreenFrame.setVisible(true);
	        		
	        resizeAll();
	        
	        SwingUtilities.invokeLater(() -> {
	        	
				if (isPiping == false)
				{
					if (fileDuration <= 40 || Main.comboResolution.getSelectedItem().toString().contains("AI"))
					{	
						if (VideoPlayerUtils.preview != null)
							VideoPlayerUtils.preview = null;
						
						VideoPlayerUtils.loadImage();
					}
					else						
					{						
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); //Use VideoPlayer.resizeAll and reload the frame	
					}
				}
	        });
	    }
	    else
	    {
	    	fullscreenPlayer = false;
	    	
	        graphicsDevice.setFullScreenWindow(null);
	        fullscreenFrame.dispose();
	        fullscreenFrame.setVisible(false);
	        Main.frame.getContentPane().add(player);
	        Main.frame.getContentPane().revalidate();
	        Main.frame.setVisible(true);
	        
	        resizeAll();
	        
	        SwingUtilities.invokeLater(() -> {
	        
		        if (isPiping == false)
				{							
		    		mouseIsPressed = false;
		    		
		    		if (fileDuration <= 40 || Main.comboResolution.getSelectedItem().toString().contains("AI"))
					{	
						if (VideoPlayerUtils.preview != null)
							VideoPlayerUtils.preview = null;
						
						VideoPlayerUtils.loadImage();
					}
					else
					{
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); //Use VideoPlayer.resizeAll and reload the frame
					}
				}	        
		        
		        if (isPiping == false)
		    		btnPlay.requestFocus();
	        });
	    }
		
		Main.windowDrag = false;
	}

	private void sliders() {
				
		waveformContainer = new JLabel() {
			
			@Override
		    protected void paintComponent(Graphics g)
		    {		
	        	Graphics2D g2 = (Graphics2D)g;
	            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
	            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
	            
	            if (waveformZoom == 1)
	            {
	            	g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
	            }
	            else
	            	g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
	            
	            //Borders
                g2.setColor(Utils.c25);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 5, 5);	
                                
                if (Main.list.getSize() > 0 && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false)
                {
	                //Mark in & out
                	if (caseApplyCutToAll.isSelected() || UIController.noVideoPlayer)
	                {
                		g2.setColor(Color.GRAY);          
	                }
                	else
                		g2.setColor(Utils.darkenColor);
	                	                
	                if (playerMarkOut > waveformContainer.getWidth())
	                	playerMarkOut = waveformContainer.getWidth();	 
	                
	                if (playerMarkIn < 0)
	                	playerMarkIn = 0;
	                
	                double time = VideoPlayerCore.bufferCurrentFrame > 0 ? VideoPlayerCore.bufferCurrentFrame : VideoPlayerCore.playerCurrentFrame;
	                
	                //Segments painting
	                if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
               		{	           
	                    for (VideoPlayerMultiCuts.CutSegment seg : VideoPlayerMultiCuts.cutSegments)
	                    {
	                        int segWidth = seg.outMark - seg.inMark;
	                         
	                        //Current segment
	                        if (VideoPlayerCore.activeSegmentIndex != -1 && VideoPlayerCore.activeSegmentIndex == seg.index && UIController.noVideoPlayer == false)
	                        {	                        	
	                        	g2.setColor(Utils.darkenColor);
	                        }
	                        else
	                        	g2.setColor(Color.GRAY);
	                        
	                        g2.fillRoundRect(seg.inMark + 1, 0, segWidth - 1, getHeight() - 1, 5, 5);
	                    }
	                    
	                    setBtnEdit(time);
               		}
               		else
               		{
	                    setBtnEdit(time);
                		
	                    //Set fillRoundRect full size while the media is currently analyzed
	                    if (VideoPlayerCore.loadMedia != null && VideoPlayerCore.loadMedia.isAlive())
	                    {
	                    	g2.fillRoundRect(0, 0, waveformContainer.getWidth(), getHeight() - 1, 5, 5);	
	                    }
	                    else
	                    	g2.fillRoundRect(playerMarkIn, 0, playerMarkOut - playerMarkIn, getHeight() - 1, 5, 5);	
               		}
	                
	                //Splitters
	                if (comboMode.isVisible() && comboMode.getSelectedItem().equals(Main.language.getProperty("splitMode")) && VideoPlayerMultiCuts.cutSegments.size() == 0)
	                {
		                g2.setColor(new Color(25, 27, 30));
		                int alpha = 255;
		                int splitTime = (int) (playerMarkIn + Math.floor((double) (waveformContainer.getSize().width * Integer.parseInt(splitValue.getText()) * FFprobe.accurateFPS / totalFrames)));
		                do {
		                	
		                	g2.fillRect(splitTime + 1, 0, 1, getHeight() - 1);
		                	
		                	splitTime += Math.floor((double) (waveformContainer.getSize().width * Integer.parseInt(splitValue.getText()) * FFprobe.accurateFPS / totalFrames));
		                	
		                	g2.setColor(new Color(25, 27, 30, alpha));
		                	
		                	alpha -= 10;
		                	
		                	if (alpha < 0)
		                		break;		             
           	
		                } while (splitTime < playerMarkOut);
	                }
	                
	                //Waveform
	                if (VideoPlayerCore.videoPath != null
	                && VideoPlayerUtils.waveform != null
	                && (caseShowWaveform.isVisible() || Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio"))) && caseShowWaveform.isSelected()
	                && (FFprobe.hasAudio || Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio")) && Main.list.getSize() > 1))
	                {
	                    g2.drawImage(VideoPlayerUtils.waveform, 0, 0, getWidth(), getHeight(), null);
	                }	                
	                
	                //Masking
	                Color maskColor = new Color(26, 27, 31, 200);
	                
	                //Do not display masks while the media is currently analyzed
	                if (VideoPlayerCore.loadMedia != null && VideoPlayerCore.loadMedia.isAlive())
	                {
	                	maskColor = new Color(26, 27, 31, 0);
	                }

	                if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
	                {
	                    List<VideoPlayerMultiCuts.CutSegment> sortedSegments = new ArrayList<>(VideoPlayerMultiCuts.cutSegments);
	                    sortedSegments.sort(Comparator.comparingInt(seg -> seg.inMark));

	                    g2.setColor(maskColor);

	                    int currentX = 0;

	                    for (VideoPlayerMultiCuts.CutSegment seg : sortedSegments)
	                    {	                    	
	                        if (seg.inMark > currentX)
	                        {
	                            //Fill the gap before this segment
	                            g2.fillRect(currentX, 0, seg.inMark - currentX, getHeight());
	                        }
	                        //Advance tracking point to the end of the current segment
	                        currentX = Math.max(currentX, seg.outMark);
	                    }

	                    //Mask the final gap (from the last segment's end to the timeline's edge)
	                    if (currentX < getWidth())
	                        g2.fillRect(currentX, 0, getWidth() - currentX, getHeight());
	                }
	                else
	                {
	                    g2.setColor(maskColor);
	                    
	                    //Mask before In-Mark
	                    if (playerMarkIn > 0) {
	                        g2.fillRoundRect(0, 0, playerMarkIn, getHeight() - 1, 5, 5);
	                    }
	                    
	                    //Mask after Out-Mark
	                    if (playerMarkOut < getWidth()) {
	                        g2.fillRoundRect(playerMarkOut, 0, getWidth() - playerMarkOut, getHeight() - 1, 5, 5);
	                    }
	                }
	                
	                //Buffer
	                if (VideoPlayerCore.bufferedFrames.size() > 0)	                	
	                {		              	                	
	                	g2.setColor(Color.GREEN);
	                	
			            double bufferPosition = Timecode.setNTSCtimecode(VideoPlayerCore.playerCurrentFrame - VideoPlayerCore.bufferedFrames.size() + 1);       
			            
			            int x = (int) Math.floor((double) (waveformContainer.getSize().width * bufferPosition) / totalFrames);
			            int width = (int) Math.floor((double) (waveformContainer.getSize().width * VideoPlayerCore.bufferedFrames.size()) / totalFrames);
			            
			            g2.drawLine(x, 1, x + width, 1);
	                }
	                
	                VideoPlayerUtils.totalDuration();
                }			
		    }
		};

		waveformContainer.setSize((Main.frame.getWidth() - 40 - Main.grpChooseFiles.getWidth() * 2) * waveformZoom, 40);
					
		waveformContainer.setPreferredSize(new Dimension(waveformContainer.getWidth(), waveformContainer.getHeight()));		
		waveformContainer.setLayout(null);
		Main.frame.getContentPane().add(waveformContainer);
		
		waveformContainer.add(comboAudioTrack);
						
		cursorHead = new JPanel() {
		    @Override
		    protected void paintComponent(Graphics grphcs) {
		        super.paintComponent(grphcs);
		        Graphics2D g2d = (Graphics2D) grphcs;
		        
		        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		        
		        int[] xPoints = {0, getWidth(), getWidth(), getWidth() / 2, 0};
		        int[] yPoints = {0, 0, getHeight() - 6, getHeight(), getHeight() - 6}; 
		        
		        //Fill
		        g2d.setColor(Utils.red);
		        g2d.fillPolygon(xPoints, yPoints, 5);

		    }
		};

		cursorHead.setOpaque(false);
		cursorHead.setSize(10, 9); 
		waveformContainer.add(cursorHead);
		
		cursorWaveform = new JPanel() {
	        @Override
	        protected void paintComponent(Graphics grphcs) {
	            super.paintComponent(grphcs);
	            Graphics2D g2d = (Graphics2D) grphcs;
	            
	            g2d.setColor(Utils.red);
	            g2d.drawLine(0, getWidth(), 0, getHeight());	
	        }
		};

		cursorWaveform.setBounds(0, 0, 1, waveformContainer.getSize().height - 1);		
		waveformContainer.add(cursorWaveform);	
		
		//Important
		playerMarkOut = waveformContainer.getWidth();
				
		//Allows to move the scrollBar value for the mouseWheel button pressed
		Point[] lastPoint = {null};
		
		waveformContainer.addMouseListener(new MouseListener(){

			@Override
			public void mouseClicked(MouseEvent e) {
			}

			@Override
			public void mouseEntered(MouseEvent e) {

				waveformContainerHasMouse = true;			
			}

			@Override
			public void mouseExited(MouseEvent e) {					
				waveformContainerHasMouse = false;
			}

			@Override
			public void mousePressed(MouseEvent e) {
				
				if (SwingUtilities.isMiddleMouseButton(e)) {
		            lastPoint[0] = SwingUtilities.convertPoint(
		                waveformContainer,
		                e.getPoint(),
		                waveformScrollPane.getViewport()
		            );
		            waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		        }
				
				if (SwingUtilities.isLeftMouseButton(e) == false)
					return;
				
				mouseIsPressed = true;
				
				if (Ncnn.isRunning)
				{
					Ncnn.process.destroy();
					
					if (VideoPlayerUtils.preview != null)
						VideoPlayerUtils.preview = null;
				}
								
				if (Main.list.getSize() > 0)
                {
					if (waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR)) || waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR)))
					{
						if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false)
							VideoPlayerMultiCuts.saveCutState();
					}
					
					//IMPORTANT
					waveformContainer.requestFocus();
					
					sliderChange = true;
					
					if (VideoPlayerCore.playerIsPlaying())
					{
						btnPlay.setIcon(new FlatSVGIcon("resources/pause.svg", 15, 15));	
						btnPlay.setName("pause");
					}
					
					if (e.getX() >= 0 && e.getX() <= waveformContainer.getWidth())
					{				
						cursorWaveform.setLocation(e.getX(), cursorWaveform.getLocation().y);
					}
					else if (e.getX() < 0)
					{				
						cursorWaveform.setLocation(0, cursorWaveform.getLocation().y);
					}
					else if (e.getX() > waveformContainer.getWidth())
					{				
						cursorWaveform.setLocation(waveformContainer.getWidth(), cursorWaveform.getLocation().y);							
					}
					
					cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
					
					//Allows to setTime to the last mousePosition
					Thread t = new Thread(new Runnable() {
						
						@Override
						public void run() {
							
							while (mouseIsPressed)
							{
								//Slow down the loop
								try {
									Thread.sleep(1);
								} catch (InterruptedException e) {}
								
								double inputTime = VideoPlayerCore.bufferCurrentFrame > 0 ? VideoPlayerCore.bufferCurrentFrame - 1: VideoPlayerCore.playerCurrentFrame;
								double value = (double) totalFrames * cursorWaveform.getLocation().x / waveformContainer.getSize().width;
									
								double target = Math.floor(Timecode.getNTSCtimecode(value));
								if (inputTime != target && mouseIsPressed)
								{
									if (VideoPlayerCore.bufferIsReadingFrames)
									{
										VideoPlayerCore.bufferIsReadingFrames = false;
										
										VideoPlayerCore.playerStop();
										try {
											VideoPlayerCore.playerThread.join();
										} catch (InterruptedException e) {
										    Thread.currentThread().interrupt();
										}
										
										//Wait setTime thread to finish	
										if (VideoPlayerCore.setTime != null)
										{
											try {
												VideoPlayerCore.setTime.join();
											} catch (InterruptedException ex) {
												ex.printStackTrace();
												Thread.currentThread().interrupt();
											}
										}
									}
									
									//NTSC framerate
									value = Timecode.getNTSCtimecode(value);
									
									VideoPlayerCore.playerSetTime(value);
																								
									//Wait setTime thread to finish	
									if (VideoPlayerCore.setTime != null)
									{
										try {
											VideoPlayerCore.setTime.join();
										} catch (InterruptedException ex) {
											ex.printStackTrace();
											Thread.currentThread().interrupt();
										}
									}
									
									//When changing segment while dragging									
									if (VideoPlayerCore.dragSegmentIndex != -1
									&& VideoPlayerCore.dragSegmentIndex != VideoPlayerCore.activeSegmentIndex)
									{
										int index = VideoPlayerCore.dragSegmentIndex;
										VideoPlayerMultiCuts.CutSegment seg = VideoPlayerMultiCuts.cutSegments.get(index);
										
										if (waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR)))
										{
											//Get the previous segment out
											if (VideoPlayerCore.dragSegmentIndex > 0)
											{
												seg.inMark = VideoPlayerMultiCuts.cutSegments.get(index - 1).outMark;
												seg.inH = VideoPlayerMultiCuts.cutSegments.get(index - 1).outH;
												seg.inM = VideoPlayerMultiCuts.cutSegments.get(index - 1).outM;
												seg.inS = VideoPlayerMultiCuts.cutSegments.get(index - 1).outS;
												seg.inF = VideoPlayerMultiCuts.cutSegments.get(index - 1).outF;
											}
											else //Set all values to 0
											{
												seg.inMark = 0;
												seg.inH = 0;
												seg.inM = 0;
												seg.inS = 0;
												seg.inF = 0;
											}
										}
										else if (waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR)))
										{	
											//Get the next segment in
											if (VideoPlayerCore.dragSegmentIndex < VideoPlayerMultiCuts.cutSegments.size() - 1)
											{
												seg.outMark = VideoPlayerMultiCuts.cutSegments.get(index + 1).inMark;
												seg.outH = VideoPlayerMultiCuts.cutSegments.get(index + 1).inH;
												seg.outM = VideoPlayerMultiCuts.cutSegments.get(index + 1).inM;
												seg.outS = VideoPlayerMultiCuts.cutSegments.get(index + 1).inS;
												seg.outF = VideoPlayerMultiCuts.cutSegments.get(index + 1).inF;
											}
											else //Set all values to waveformContainer width
											{
												seg.outMark = waveformContainer.getWidth();
											}
										}
										
										//Allows to stop dragging when changing activeSegmentIndex value
										waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
									}
									
									VideoPlayerCore.dragSegmentIndex = VideoPlayerCore.activeSegmentIndex;
									
									double time = VideoPlayerCore.bufferCurrentFrame > 0 ? VideoPlayerCore.bufferCurrentFrame : VideoPlayerCore.playerCurrentFrame;
									
									//Set markers, sliderChange check is to make sure to not change in/out if mouse has been released
									if (waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR)) && sliderChange)
									{
										if (cursorWaveform.getX() < playerMarkOut)
										{
											VideoPlayerUtils.updateGrpIn(time);
											
											VideoPlayerUtils.setMarkers();
										}
									}
									else if (waveformContainer.getCursor().equals(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR)) && sliderChange)
									{
										if (cursorWaveform.getX() > playerMarkIn)
										{
											VideoPlayerUtils.updateGrpOut(time + 1);
											
											VideoPlayerUtils.setMarkers();
										}
									}
								}
							}
						}				
					});
					t.start();
                }
			}

			@Override
			public void mouseReleased(MouseEvent e) {	

				if (SwingUtilities.isMiddleMouseButton(e)) {
		            lastPoint[0] = null;
		            waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
		        }
				
				if (Main.list.getSize() > 0)
                {						
					sliderChange = false;
					
					Thread t = new Thread(new Runnable() {
						
						@Override
						public void run() {

							//Wait setTime thread to finish	
							if (VideoPlayerCore.setTime != null)
							{
								try {
									VideoPlayerCore.setTime.join();
								} catch (InterruptedException ex) {
									ex.printStackTrace();
									Thread.currentThread().interrupt();
								}
							}
							
							mouseIsPressed = false;
							
							//Reload the frame to apply bicubic filter			
							VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);	
							
							//Wait setTime thread to finish	
							if (VideoPlayerCore.setTime != null)
							{
								try {
									VideoPlayerCore.setTime.join();
								} catch (InterruptedException ex) {
									ex.printStackTrace();
									Thread.currentThread().interrupt();
								}
							}
							
							if (VideoPlayerCore.playerIsPlaying())
							{
								VideoPlayerCore.playerLoop = true;
							}
							else
								VideoPlayerCore.playerLoop = false;
												
							waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
							
							double time = VideoPlayerCore.bufferCurrentFrame > 0 ? VideoPlayerCore.bufferCurrentFrame : VideoPlayerCore.playerCurrentFrame;
							setBtnEdit(time);
							
							//FileList
							VideoPlayerUtils.setFileList();
							
							VideoPlayerCore.dragSegmentIndex = -1;
						}				
					});
					t.start();
                }								
			}
			
		});		

		waveformContainer.addMouseMotionListener(new MouseMotionListener() {
			
			@Override
			public void mouseDragged(MouseEvent e) {
						
				if (SwingUtilities.isMiddleMouseButton(e))
				{
				if (lastPoint[0] != null) {

			            Point current = SwingUtilities.convertPoint(
			                waveformContainer,
			                e.getPoint(),
			                waveformScrollPane.getViewport()
			            );

			            int dx = current.x - lastPoint[0].x;

			            JScrollBar bar = waveformScrollPane.getHorizontalScrollBar();
			            bar.setValue(bar.getValue() - dx);

			            lastPoint[0] = current;
			        }
				}
				
				if (SwingUtilities.isLeftMouseButton(e) == false)
					return;
				
				if (Main.list.getSize() > 0)
                {
					if (e.getX() > 0 && e.getX() <= waveformContainer.getWidth())
					{
						sliderChange = true;					
						cursorWaveform.setLocation(e.getX(), cursorWaveform.getLocation().y);
						cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
					}
					else if (e.getX() <= 0)
					{					
						sliderChange = true;					
						cursorWaveform.setLocation(0, cursorWaveform.getLocation().y);	
						cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
					}
					else if (e.getX() > waveformContainer.getWidth())
					{
						sliderChange = true;		
						cursorWaveform.setLocation(waveformContainer.getWidth(), cursorWaveform.getLocation().y);
						cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
					}
					
					if (cursorWaveform.getX() > waveformScrollPane.getWidth() + waveformScrollPane.getHorizontalScrollBar().getValue())
					{
						waveformScrollPane.getHorizontalScrollBar().setValue(cursorWaveform.getX() - (waveformContainer.getWidth() / waveformZoom) + 1);
					}
					else if (cursorWaveform.getX() < waveformScrollPane.getHorizontalScrollBar().getValue())
					{
						waveformScrollPane.getHorizontalScrollBar().setValue(cursorWaveform.getX());
					}
					
					cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());										
                }
			}

			@Override
			public void mouseMoved(MouseEvent e) {	
				
				if (UIController.noVideoPlayer)
					return;
				
				if (caseApplyCutToAll.isVisible() == false || caseApplyCutToAll.isSelected() == false)
				{
					if (e.getX() >= playerMarkIn - 5 && e.getX() <= playerMarkIn + 5)
					{
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR));						
					}
					else if (e.getX() >= playerMarkOut - 5 && e.getX() <= playerMarkOut + 5)
					{
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
					}
					else
						waveformContainer.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
				}
			}
		
		});
		
		waveformContainer.addMouseWheelListener(new MouseWheelListener() {

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
								
				if (e.getPreciseWheelRotation() < 0)
				{
		            if (waveformZoom < 100)
		            {
		            	if (waveformZoom >= 20)
		            	{
		            		waveformZoom += 10;
		            	}
		            	else
		            		waveformZoom += 1;
		            }
		        }
				else
				{
					if (waveformZoom > 1)
		            {
						if (waveformZoom >= 20)
		            	{
		            		waveformZoom -= 10;
		            	}
		            	else
		            	{
		            		waveformZoom -= 1;
		            	}
		            }
		        }
				
				waveformContainer.setSize(waveformScrollPane.getWidth() * waveformZoom, waveformScrollPane.getHeight() - waveformScrollPane.getHorizontalScrollBar().getHeight());
				waveformContainer.setPreferredSize(new Dimension(waveformContainer.getWidth(), waveformContainer.getHeight()));	

				VideoPlayerUtils.setMarkers();
				
				if (VideoPlayerCore.bufferCurrentFrame > 0)
				{
					cursorWaveform.setLocation((int) Math.floor((double) (waveformContainer.getWidth() * Timecode.setNTSCtimecode(VideoPlayerCore.bufferCurrentFrame)) / totalFrames), 0);
				}
				else
					cursorWaveform.setLocation((int) Math.floor((double) (waveformContainer.getWidth() * Timecode.setNTSCtimecode(VideoPlayerCore.playerCurrentFrame)) / totalFrames), 0);
					
				cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
				
				cursorCurrentFrame.setLocation(cursorWaveform.getX(), 0);
							
				//Center cursor
				int viewportWidth = waveformScrollPane.getViewport().getWidth();
				int newViewPosX = cursorWaveform.getX() - (viewportWidth / 2);
				int maxViewPosX = waveformContainer.getWidth() - viewportWidth;
				newViewPosX = Math.max(0, Math.min(newViewPosX, maxViewPosX));
				waveformScrollPane.getViewport().setViewPosition(new Point(newViewPosX, 0));			
				
				//Thumbnails
		        thumbnails.repaint();
			}
			
		});
			
		cursorCurrentFrame = new JPanel() {
	        @Override
	        protected void paintComponent(Graphics grphcs) {
	            super.paintComponent(grphcs);
	            Graphics2D g2d = (Graphics2D) grphcs;
	            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));	            
	            
	            g2d.setColor(Utils.red);
	            g2d.drawLine(0, 0, 0, waveformContainer.getHeight());
	        }
		};
		cursorCurrentFrame.setOpaque(false);
		waveformContainer.add(cursorCurrentFrame);
				
		waveformScrollPane = new JScrollPane();
		waveformScrollPane.getViewport().add(waveformContainer);
		waveformScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		waveformScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
		waveformScrollPane.getViewport().setOpaque(false);
		waveformScrollPane.setBorder(null);
	    Main.frame.getContentPane().add(waveformScrollPane, BorderLayout.CENTER);
		
	    waveformScrollPane.getViewport().addChangeListener(e -> thumbnails.repaint());
	    
		sliderVolume.setName("sliderVolume");	
		sliderVolume.setVisible(false);
		sliderVolume.setValue(50);
		Main.frame.getContentPane().add(sliderVolume);
				
		sliderVolume.addChangeListener(new ChangeListener() {

			@Override
			public void stateChanged(ChangeEvent arg0) {
				
				if (VideoPlayerCore.playerAudio != null && VideoPlayerCore.playerAudio.isAlive())
				{
					float gain = (float) sliderVolume.getValue() / 100;   
					float dB = (float) ((float) (Math.log(gain) / Math.log(10.0) * 20.0) + ((float) sliderVolume.getValue() / ((float) 100 / 6)));
			        if (VideoPlayerCore.gainControl != null)
			        	VideoPlayerCore.gainControl.setValue(dB);
				}
			}
			
		});
		
		lblVolume = new JLabel(new FlatSVGIcon("resources/volume.svg", 15, 15));
		lblVolume.setFont(new Font("", Font.PLAIN, 12));
		lblVolume.setVisible(false);
		lblVolume.setSize(lblVolume.getPreferredSize().width + 3, 16);			
		lblVolume.setLocation(btnGoToOut.getX() + btnGoToOut.getWidth() + 7, sliderVolume.getY() + 2);	
		
		lblVolume.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {

				if (SwingUtilities.isLeftMouseButton(e))
				{
					if (sliderVolume.getValue() > 0)
					{
						sliderVolume.setValue(0);
					}
					else
						sliderVolume.setValue(50);
				}
				else if (SwingUtilities.isRightMouseButton(e))
				{
					AudioFormat format = new AudioFormat(48000, 16, 2, true, false);
			        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);

			        JPopupMenu popupList = new JPopupMenu();
			        			                
			        Mixer.Info[] mixers = AudioSystem.getMixerInfo();
			        for (int i = 0; i < mixers.length; i++) {
			            Mixer mixer = AudioSystem.getMixer(mixers[i]);
			            if (mixer.isLineSupported(info)) {
			            	
			            	Mixer.Info currentMixerInfo = mixers[i];
			                
			                JMenuItem item = new JMenuItem(currentMixerInfo.getName());
			                item.addActionListener(ev -> {
			                    Mixer selected = AudioSystem.getMixer(currentMixerInfo);
			                    VideoPlayerCore.audioHardwareOutput = selected;
			                    VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
			                });
			            	
			            	popupList.add(item);
			            }
			        }
			        
			        popupList.show(lblVolume, e.getX() - 30, e.getY());
				}
				
			}
			
		});	
		
		Main.frame.getContentPane().add(lblVolume);
		
		thumbnails = new JLabel() {
		    @Override
		    protected void paintComponent(Graphics g) {
		        super.paintComponent(g);

		        if (caseShowThumbnails.isVisible() && caseShowThumbnails.isSelected())
		        {
			        Graphics2D g2d = (Graphics2D) g.create();
			        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
	
			        int h = getHeight();
			        int containerW = waveformContainer.getWidth();
			        int viewX = waveformScrollPane.getViewport().getViewPosition().x;
	
			        int marginHeight = 4;      // Height of top/bottom film margins
			        int holeWidth = 6;         // Width of each sprocket hole
			        int holeHeight = 4;        // Height of each sprocket hole
			        int holeSpacing = 14;      // Distance between sprocket holes
			        int holeCornerRadius = 2;
	
			        int frameY = marginHeight;
			        int frameH = h - (marginHeight * 2); // Center video track height
	
			        // Main dark film substrate (behind everything)
			        g2d.setColor(new Color(18, 18, 18));
			        g2d.fillRect(0, 0, containerW, h);
	
			        // Center track background (slightly lighter dark tone)
			        g2d.setColor(new Color(10, 10, 10));
			        g2d.fillRect(0, frameY, containerW, frameH);
	
			        // DRAW CONTINUOUS SPROCKET HOLES (TOP & BOTTOM)
			        int firstHoleX = - (viewX % holeSpacing);
			        g2d.setColor(new Color(40, 40, 40)); // Dark cutout color for sprocket holes
	
			        for (int x = firstHoleX; x <= containerW + holeSpacing; x += holeSpacing) {
			            // Top sprocket hole
			            g2d.fillRoundRect(x, (marginHeight - holeHeight) / 2, holeWidth, holeHeight, holeCornerRadius, holeCornerRadius);
			            // Bottom sprocket hole
			            g2d.fillRoundRect(x, h - marginHeight + (marginHeight - holeHeight) / 2, holeWidth, holeHeight, holeCornerRadius, holeCornerRadius);
			        }
	
			        // Thin divider lines separating film margins from the video area
			        g2d.setColor(new Color(35, 35, 35));
			        g2d.drawLine(0, frameY - 1, containerW, frameY - 1);
			        g2d.drawLine(0, h - marginHeight, containerW, h - marginHeight);
	
			        // DRAW THUMBNAILS & FRAME BORDERS	
			        if (VideoPlayerUtils.allThumbnails != null && VideoPlayerUtils.allThumbnails[0] != null)
			        {
			            BufferedImage frameImg = VideoPlayerUtils.allThumbnails[0];
			            int totalFrames = VideoPlayerUtils.allThumbnails.length;
			            int imgW = frameImg.getWidth();
		
			            int maxFitting = Math.max(1, containerW / imgW);
			            int step = Math.max(1, (int) Math.ceil((double) totalFrames / maxFitting));
		
			            int renderedCount = 0;
			            for (int i = 0; i < totalFrames; i += step) {
			                renderedCount++;
			            }
		
			            double spacing = renderedCount > 1 
			                ? (double) (containerW - (renderedCount * imgW)) / (renderedCount - 1) 
			                : 0;
		
			            int renderIndex = 0;
			            for (int i = 0; i < totalFrames; i += step) {
			                frameImg = VideoPlayerUtils.allThumbnails[i];
			                if (frameImg != null) {
			                    int xPos = (int) Math.round(renderIndex * (imgW + spacing)) - viewX;
		
			                    if (xPos >= 0 && (xPos + imgW) <= containerW) {
			                        // Draw image inside the center track (between top/bottom margins)
			                        g2d.drawImage(frameImg, xPos, frameY, imgW, frameH, this);
		
			                        // Film frame border around each thumbnail (simulates physical cell borders)
			                        g2d.setColor(new Color(0, 0, 0, 180));
			                        g2d.drawRect(xPos, frameY, imgW - 1, frameH - 1);
		
			                        // 1px subtle inner highlight line for frame separation
			                        g2d.setColor(new Color(255, 255, 255, 20));
			                        g2d.drawRect(xPos + 1, frameY + 1, imgW - 3, frameH - 3);
			                    }
		
			                    renderIndex++;
			                }
			            } 
			        }
			        
			        g2d.dispose();
		        }
		    }
		};

		Main.frame.getContentPane().add(thumbnails);
	}
	
	private static long markInFrame() {
		try {
			return (Long.parseLong(caseInH.getText()) * 3600 + Long.parseLong(caseInM.getText()) * 60 + Long.parseLong(caseInS.getText())) * 1000L + Long.parseLong(caseInF.getText());
		} catch (Exception e) {
			return 0;
		}
	}
	
	private void grpIn(){
				
		caseInH = new JTextField();
		caseInH.setVisible(false);
		caseInH.setName("caseInH");
		caseInH.setText("00");
		caseInH.setHorizontalAlignment(SwingConstants.RIGHT);
		caseInH.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseInH.setColumns(10);
		Main.frame.getContentPane().add(caseInH);
		
		caseInM = new JTextField();
		caseInM.setVisible(false);
		caseInM.setName("caseInM");
		caseInM.setText("00");
		caseInM.setHorizontalAlignment(SwingConstants.RIGHT);
		caseInM.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseInM.setColumns(10);
		Main.frame.getContentPane().add(caseInM);
		
		caseInS = new JTextField();
		caseInS.setVisible(false);
		caseInS.setName("caseInS");
		caseInS.setText("00");
		caseInS.setHorizontalAlignment(SwingConstants.RIGHT);
		caseInS.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseInS.setColumns(10);
		caseInS.setBounds(caseInM.getX() + caseInM.getWidth() + 2, 17, 21, 21);
		Main.frame.getContentPane().add(caseInS);
		
		caseInF = new JTextField();
		caseInF.setVisible(false);
		caseInF.setName("caseInF");
		caseInF.setText("00");
		caseInF.setHorizontalAlignment(SwingConstants.RIGHT);
		caseInF.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseInF.setColumns(10);
		Main.frame.getContentPane().add(caseInF);
				
		caseInH.setBounds(waveformScrollPane.getX() - 2, btnPrevious.getY(), 21, 21);
		caseInM.setBounds(caseInH.getX() + caseInH.getWidth(), caseInH.getY(), 21, 21);
		caseInS.setBounds(caseInM.getX() + caseInM.getWidth(), caseInH.getY(), 21, 21);
		caseInF.setBounds(caseInS.getX() + caseInS.getWidth(), caseInH.getY(), 21, 21);	
		
		sliderSpeed = new JSlider();
		sliderSpeed.setMaximum(4);
		sliderSpeed.setValue(2);
		sliderSpeed.setVisible(false);
		sliderSpeed.setMinorTickSpacing(1);
		sliderSpeed.setMajorTickSpacing(1);
		sliderSpeed.setSize(80, 22);
	
		if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio")) == false)
			Main.frame.getContentPane().add(sliderSpeed);

		sliderSpeed.addMouseMotionListener(new MouseMotionListener() {
			
			@Override
			public void mouseDragged(MouseEvent e) {
				
				if (sliderSpeed.isEnabled())
				{
					if (e.getX() < 20)
					{
						sliderSpeed.setValue(0);
						lblSpeed.setText("x0.25");
					}
					else if (e.getX() > 10 && e.getX() < 30)
					{
						sliderSpeed.setValue(1);
						lblSpeed.setText("x0.5");
					}
					else if (e.getX() > 30 && e.getX() < 50)
					{
						sliderSpeed.setValue(2);
						lblSpeed.setText("x1");
					}
					else if (e.getX() > 50 && e.getX() < 70)
					{
						sliderSpeed.setValue(3);
						lblSpeed.setText("x1.5");
					}
					else if (e.getX() > 70)
					{
						sliderSpeed.setValue(4);
						lblSpeed.setText("x2");
					}
					
					lblSpeed.setBounds(sliderSpeed.getX() - lblSpeed.getPreferredSize().width - 2, sliderSpeed.getY() + 2, lblSpeed.getPreferredSize().width, 16);
				}
			}

			@Override
			public void mouseMoved(MouseEvent arg0) {	
				
			}
			
		});
		
		sliderSpeed.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
				if (e.getClickCount() == 2 && sliderSpeed.isEnabled())
				{
					sliderSpeed.setValue(2);
					lblSpeed.setText("x1");
					
					if (VideoPlayerCore.playerCurrentFrame > 0)
					{
						frameIsComplete = false;
									
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);	
					}					
				}
			}	
			
			@Override
			public void mouseReleased(MouseEvent e) {
					
				if (sliderSpeed.isEnabled())
				{
					if (e.getX() < 20)
					{
						sliderSpeed.setValue(0);
						lblSpeed.setText("x0.25");
					}
					else if (e.getX() > 10 && e.getX() < 30)
					{
						sliderSpeed.setValue(1);
						lblSpeed.setText("x0.5");
					}
					else if (e.getX() > 30 && e.getX() < 50)
					{
						sliderSpeed.setValue(2);
						lblSpeed.setText("x1");
					}
					else if (e.getX() > 50 && e.getX() < 70)
					{
						sliderSpeed.setValue(3);
						lblSpeed.setText("x1.5");
					}
					else if (e.getX() > 70)
					{
						sliderSpeed.setValue(4);
						lblSpeed.setText("x2");
					}
					
					lblSpeed.setBounds(sliderSpeed.getX() - lblSpeed.getPreferredSize().width - 2, sliderSpeed.getY() + 2, lblSpeed.getPreferredSize().width, 16);
									
					if (VideoPlayerCore.playerCurrentFrame > 0)
					{
						frameIsComplete = false;
									
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);	
					}	
				}
			}

		});
				
		lblSpeed = new JLabel("x1"); //0.25 allow to get max preferred size width
		lblSpeed.setHorizontalAlignment(SwingConstants.RIGHT);
		lblSpeed.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		lblSpeed.setVisible(false);
		if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio")) == false)
			Main.frame.getContentPane().add(lblSpeed);
		
		caseInH.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				
				if (caseInH.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseInH.setText(String.valueOf(Integer.parseInt(caseInH.getText()) + 1));
						
						if (caseInH.getText().length() == 1)
							caseInH.setText("0" + caseInH.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseInH.setText(String.valueOf(Integer.parseInt(caseInH.getText()) - 1));
						
						if (caseInH.getText().length() == 1)
							caseInH.setText("0" + caseInH.getText());
					}
				}
				
				if (caseInH.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseInH.getText().length() == 1)
						caseInH.setText("0" + caseInH.getText());

					VideoPlayerUtils.updateTimeIn();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
					e.consume(); 
				else if (caseInH.getText().length() >= 2)
					caseInH.setText("");				
			}			
			
		});
		
		caseInH.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseInH.getText().length() == 1)
					caseInH.setText("0" + caseInH.getText());	
			}
			
		});
		
		caseInM.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {	
				
				if (caseInM.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseInM.setText(String.valueOf(Integer.parseInt(caseInM.getText()) + 1));
						
						if (caseInM.getText().length() == 1)
							caseInM.setText("0" + caseInM.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseInM.setText(String.valueOf(Integer.parseInt(caseInM.getText()) - 1));
						
						if (caseInM.getText().length() == 1)
							caseInM.setText("0" + caseInM.getText());
					}
				}
				
				if (caseInM.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseInM.getText().length() == 1)
						caseInM.setText("0" + caseInM.getText());

					VideoPlayerUtils.updateTimeIn();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume(); 
				else if (caseInM.getText().length() >= 2)
					caseInM.setText("");				
			}
			
		});
		
		caseInM.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseInM.getText().length() == 1)
					caseInM.setText("0" + caseInM.getText());		
			}
			
		});
		
		caseInS.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {	
				
				if (caseInS.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseInS.setText(String.valueOf(Integer.parseInt(caseInS.getText()) + 1));
						
						if (caseInS.getText().length() == 1)
							caseInS.setText("0" + caseInS.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseInS.setText(String.valueOf(Integer.parseInt(caseInS.getText()) - 1));
						
						if (caseInS.getText().length() == 1)
							caseInS.setText("0" + caseInS.getText());
					}
				}
				
				if (caseInS.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseInS.getText().length() == 1)
						caseInS.setText("0" + caseInS.getText());				

					VideoPlayerUtils.updateTimeIn();
				}						
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume(); 
				else if (caseInS.getText().length() >= 2)
					caseInS.setText("");
			}
			
		});
		
		caseInS.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseInS.getText().length() == 1)
					caseInS.setText("0" + caseInS.getText());
			}
			
		});
		
		caseInF.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {	
				
				if (caseInF.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseInF.setText(String.valueOf(Integer.parseInt(caseInF.getText()) + 1));
						
						if (caseInF.getText().length() == 1)
							caseInF.setText("0" + caseInF.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseInF.setText(String.valueOf(Integer.parseInt(caseInF.getText()) - 1));
						
						if (caseInF.getText().length() == 1)
							caseInF.setText("0" + caseInF.getText());
					}
				}
				
				if (caseInF.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseInF.getText().length() == 1)
						caseInF.setText("0" + caseInF.getText());

					VideoPlayerUtils.updateTimeIn();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume();
				else if (caseInF.getText().length() >= 2)
					caseInF.setText("");	
			}
			
		});
	
		caseInF.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseInF.getText().length() == 1)
					caseInF.setText("0" + caseInF.getText());		
			}
			
		});
	
	}
	
	private static long markOutFrame() {
		try {
			return (Long.parseLong(caseOutH.getText()) * 3600 + Long.parseLong(caseOutM.getText()) * 60 + Long.parseLong(caseOutS.getText())) * 1000L + Long.parseLong(caseOutF.getText());
		} catch (Exception e) {
			return Long.MAX_VALUE;
		}
	}
	
	private void grpOut(){
		
		caseOutH = new JTextField();
		caseOutH.setVisible(false);
		caseOutH.setName("caseOutH");
		caseOutH.setText("00");
		caseOutH.setHorizontalAlignment(SwingConstants.RIGHT);
		caseOutH.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseOutH.setColumns(10);
		Main.frame.getContentPane().add(caseOutH);
				
		caseOutM = new JTextField();
		caseOutM.setVisible(false);
		caseOutM.setName("caseOutM");
		caseOutM.setText("00");
		caseOutM.setHorizontalAlignment(SwingConstants.RIGHT);
		caseOutM.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseOutM.setColumns(10);
		Main.frame.getContentPane().add(caseOutM);
		
		caseOutS = new JTextField();
		caseOutS.setVisible(false);
		caseOutS.setName("caseOutS");
		caseOutS.setText("00");
		caseOutS.setHorizontalAlignment(SwingConstants.RIGHT);
		caseOutS.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseOutS.setColumns(10);
		Main.frame.getContentPane().add(caseOutS);
		
		caseOutF = new JTextField();
		caseOutF.setVisible(false);
		caseOutF.setName("caseOutF");
		caseOutF.setText("00");
		caseOutF.setHorizontalAlignment(SwingConstants.RIGHT);
		caseOutF.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		caseOutF.setColumns(10);
		Main.frame.getContentPane().add(caseOutF);
				
		caseOutH.setBounds(waveformScrollPane.getX() + waveformScrollPane.getWidth() - 21 * 4, caseInH.getY(), 21, 21);
		caseOutM.setBounds(caseOutH.getX() + caseOutH.getWidth(), caseOutH.getY(), 21, 21);
		caseOutS.setBounds(caseOutM.getX() + caseOutM.getWidth(), caseOutH.getY(), 21, 21);
		caseOutF.setBounds(caseOutS.getX() + caseOutS.getWidth(), caseOutH.getY(), 21, 21);
		
		caseOutH.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				
				if (caseOutH.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseOutH.setText(String.valueOf(Integer.parseInt(caseOutH.getText()) + 1));
						
						if (caseOutH.getText().length() == 1)
							caseOutH.setText("0" + caseOutH.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseOutH.setText(String.valueOf(Integer.parseInt(caseOutH.getText()) - 1));
						
						if (caseOutH.getText().length() == 1)
							caseOutH.setText("0" + caseOutH.getText());
					}
				}

				if (caseOutH.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseOutH.getText().length() == 1)
						caseOutH.setText("0" + caseOutH.getText());
					
					VideoPlayerUtils.updateTimeOut();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume(); 	
				else if (caseOutH.getText().length() >= 2)
					caseOutH.setText("");	
			}
			
		});
		
		caseOutH.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseOutH.getText().length() == 1)
					caseOutH.setText("0" + caseOutH.getText());	
			}
			
		});
		
		caseOutM.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {	
				
				if (caseOutM.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseOutM.setText(String.valueOf(Integer.parseInt(caseOutM.getText()) + 1));
						
						if (caseOutM.getText().length() == 1)
							caseOutM.setText("0" + caseOutM.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseOutM.setText(String.valueOf(Integer.parseInt(caseOutM.getText()) - 1));
						
						if (caseOutM.getText().length() == 1)
							caseOutM.setText("0" + caseOutM.getText());
					}
				}
				
				if (caseOutM.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseOutM.getText().length() == 1)
						caseOutM.setText("0" + caseOutM.getText());

					VideoPlayerUtils.updateTimeOut();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume(); 
				else if (caseOutM.getText().length() >= 2)
					caseOutM.setText("");				
			}
			
		});
		
		caseOutM.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseOutM.getText().length() == 1)
					caseOutM.setText("0" + caseOutM.getText());		
			}
			
		});
		
		caseOutS.addKeyListener(new KeyListener(){

			@Override
			public void keyPressed(KeyEvent e) {
			}
			
			@Override
			public void keyReleased(KeyEvent e) {	
				
				if (caseOutS.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseOutS.setText(String.valueOf(Integer.parseInt(caseOutS.getText()) + 1));
						
						if (caseOutS.getText().length() == 1)
							caseOutS.setText("0" + caseOutS.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseOutS.setText(String.valueOf(Integer.parseInt(caseOutS.getText()) - 1));
						
						if (caseOutS.getText().length() == 1)
							caseOutS.setText("0" + caseOutS.getText());
					}
				}
				
				if (caseOutS.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseOutS.getText().length() == 1)
						caseOutS.setText("0" + caseOutS.getText());

					VideoPlayerUtils.updateTimeOut();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume(); 
				else if (caseOutS.getText().length() >= 2)
					caseOutS.setText("");
			}
			
		});
		
		caseOutS.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseOutS.getText().length() == 1)
					caseOutS.setText("0" + caseOutS.getText());	
			}
			
		});
		
		caseOutF.addKeyListener(new KeyListener(){
			
			@Override
			public void keyPressed(KeyEvent e) {
			}
			
			@Override
			public void keyReleased(KeyEvent e) {	
				
				if (caseOutF.getText().isEmpty() == false)
				{
					if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_RIGHT)
					{
						caseOutF.setText(String.valueOf(Integer.parseInt(caseOutF.getText()) + 1));
						
						if (caseOutF.getText().length() == 1)
							caseOutF.setText("0" + caseOutF.getText());
					}
					
					if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_LEFT)
					{
						caseOutF.setText(String.valueOf(Integer.parseInt(caseOutF.getText()) - 1));
						
						if (caseOutF.getText().length() == 1)
							caseOutF.setText("0" + caseOutF.getText());
					}
				}

				if (caseOutF.getText().length() > 1 || e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					if (caseOutF.getText().length() == 1)
						caseOutF.setText("0" + caseOutF.getText());

					VideoPlayerUtils.updateTimeOut();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {	
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
		            e.consume(); 
				else if (caseOutF.getText().length() >= 2)
					caseOutF.setText("");
			}			
		});
		
		caseOutF.addFocusListener(new FocusAdapter() {

			@Override
			public void focusLost(FocusEvent arg0) {
				if (caseOutF.getText().length() == 1)
					caseOutF.setText("0" + caseOutF.getText());	
			}
			
		});	
	
	}
		
	private void playerOptions() {
		
		FlatSVGIcon normalIcon = new FlatSVGIcon("resources/thumbnails.svg", 20, 20);
		normalIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
		    if (color == null) return Color.DARK_GRAY;
		    return new Color(
		        Math.max(0, (int)(color.getRed() * 0.6)),
		        Math.max(0, (int)(color.getGreen() * 0.6)),
		        Math.max(0, (int)(color.getBlue() * 0.6)),
		        color.getAlpha()
		    );
		}));

		FlatSVGIcon selectedIcon = new FlatSVGIcon("resources/thumbnails.svg", 20, 20);
		
		caseShowThumbnails.setIcon(normalIcon);
		caseShowThumbnails.setToolTipText(Main.language.getProperty("caseShowThumbnails"));
		caseShowThumbnails.setSelectedIcon(selectedIcon);	
		caseShowThumbnails.setName("caseShowThumbnails");	
		caseShowThumbnails.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		caseShowThumbnails.setSelected(false);
		Main.frame.getContentPane().add(caseShowThumbnails);
		
		caseShowThumbnails.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				if (caseShowThumbnails.isSelected())
				{
					//Generate filmstrip
					VideoPlayerUtils.generateThumbnails();
				}
				else
				{
					VideoPlayerUtils.stopThumbnailsCreation();
				}
				
				resizeAll();				
			}
			
		});
		
		normalIcon = new FlatSVGIcon("resources/waveform.svg", 30, 20);
		normalIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
		    if (color == null) return Color.DARK_GRAY;
		    return new Color(
		        Math.max(0, (int)(color.getRed() * 0.6)),
		        Math.max(0, (int)(color.getGreen() * 0.6)),
		        Math.max(0, (int)(color.getBlue() * 0.6)),
		        color.getAlpha()
		    );
		}));

		selectedIcon = new FlatSVGIcon("resources/waveform.svg", 30, 20);

		caseShowWaveform.setIcon(normalIcon);
		caseShowWaveform.setSelectedIcon(selectedIcon);	
		caseShowWaveform.setToolTipText(Main.language.getProperty("caseShowWaveform"));
		caseShowWaveform.setName("caseShowWaveform");	
		caseShowWaveform.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		caseShowWaveform.setSelected(true);
		Main.frame.getContentPane().add(caseShowWaveform);
		
		caseShowWaveform.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				if (caseShowWaveform.isSelected())
				{
					if (VideoPlayerUtils.waveform != null)
					{
						VideoPlayerUtils.generateWaveform(false);
					}
					else
						VideoPlayerUtils.generateWaveform(true);
				}
				else
				{
					if (VideoPlayerUtils.addWaveformIsRunning)
					{									
						VideoPlayerUtils.stopWaveformCreation();
					}					
				}
				
				waveformContainer.repaint();
			}
		});
				
		normalIcon = new FlatSVGIcon("resources/vumeter.svg", 20, 20);
		normalIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> {
		    if (color == null) return Color.DARK_GRAY;
		    return new Color(
		        Math.max(0, (int)(color.getRed() * 0.6)),
		        Math.max(0, (int)(color.getGreen() * 0.6)),
		        Math.max(0, (int)(color.getBlue() * 0.6)),
		        color.getAlpha()
		    );
		}));

		selectedIcon = new FlatSVGIcon("resources/vumeter.svg", 20, 20);

		caseVuMeter.setIcon(normalIcon);
		caseVuMeter.setSelectedIcon(selectedIcon);		
		caseVuMeter.setToolTipText(Main.language.getProperty("caseVuMeter"));
		caseVuMeter.setName("caseVuMeter");	
		caseVuMeter.setFont(new Font(Main.mainFont, Font.PLAIN, 12));	
		caseVuMeter.setSelected(true);
		Main.frame.getContentPane().add(caseVuMeter);
		
		caseVuMeter.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent arg0) {
				
				if (VideoPlayerCore.bufferedFrames.size() > 0)
				{				
					//Clear the buffer
					VideoPlayerCore.bufferedFrames.clear();
				}
				
				frameIsComplete = false;
							
				VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame);
			}

		});
					
		casePlaySound.setName("casePlaySound");	
		casePlaySound.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		casePlaySound.setSelected(true);
		casePlaySound.setVisible(false);
		Main.frame.getContentPane().add(casePlaySound);
					
		caseInternalTc = new JCheckBox(Main.language.getProperty("caseTcInterne"));
		caseInternalTc.setVisible(false);
		caseInternalTc.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		Main.frame.getContentPane().add(caseInternalTc);	
		
		splitValue = new JTextField();
		splitValue.setName("splitValue");
		splitValue.setText("10");
		splitValue.setVisible(false);
		splitValue.setHorizontalAlignment(SwingConstants.RIGHT);
		splitValue.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		splitValue.setColumns(10);
		Main.frame.getContentPane().add(splitValue);
		
		splitValue.addKeyListener(new KeyListener() {

			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				
				if (splitValue.getText().length() > 0 && e.getKeyCode() == KeyEvent.VK_ENTER)
				{
					waveformContainer.repaint();
				}
			}

			@Override
			public void keyTyped(KeyEvent e) {
				char caracter = e.getKeyChar();											
				if (String.valueOf(caracter).matches("[0-9]+") == false && caracter != '￿' || String.valueOf(caracter).matches("[éèçàù]"))
					e.consume(); 
				else if (splitValue.getText().length() >= 4)
					splitValue.setText("");					
			}
			
		});
		
		lblSplitSec = new JLabel(Main.language.getProperty("lblSec"));
		lblSplitSec.setHorizontalAlignment(SwingConstants.RIGHT);
		lblSplitSec.setFont(new Font(Main.mainFont, Font.PLAIN, 12));
		lblSplitSec.setVisible(false);
		lblSplitSec.setBounds(splitValue.getX() + splitValue.getWidth() + 2, splitValue.getY(), lblSplitSec.getPreferredSize().width, 16);
		Main.frame.getContentPane().add(lblSplitSec);
		
		comboMode.setName("comboMode");
		comboMode.setVisible(false);
		comboMode.setFont(new Font(Main.mainFont, Font.PLAIN, 11));
		comboMode.setMaximumRowCount(3);
		comboMode.setSize(76, 22);
		if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio")) == false)
			Main.frame.getContentPane().add(comboMode);
		
		comboMode.addActionListener(new ActionListener()
		{

			@Override
			public void actionPerformed(ActionEvent arg0) {				
				updateCutMode();
				updateIconsPositions();
			}
	
		});
		
		lblMode = new JLabel(Main.language.getProperty("mode"));
		lblMode.setVisible(false);
		lblMode.setHorizontalAlignment(SwingConstants.RIGHT);
		lblMode.setFont(new Font(Main.mainFont, Font.PLAIN, 13));
		if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false && Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionReplaceAudio")) == false)
			Main.frame.getContentPane().add(lblMode);
		
		caseInternalTc.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent arg0) {
    			
				if (caseInternalTc.isSelected())
				{
					FFprobe.Data(VideoPlayerCore.videoPath);
					try {
						FFprobe.threadData.join();
					} catch (InterruptedException er) {
					    Thread.currentThread().interrupt();
					}							
					
					if (FFprobe.timecode1.equals(""))
	    			{
	    				Mediainfo.run(VideoPlayerCore.videoPath, false);
	    				
	    				try {
	    					Mediainfo.runProcess.join();
						} catch (InterruptedException e) {
						    Thread.currentThread().interrupt();
						}	    				
	    			}
					
					if (FFprobe.timecode1.equals(""))
					{
						caseInternalTc.setSelected(false);
						offset = 0;
					}
					else
					{
						offset = Integer.valueOf(FFprobe.timecode1) * 3600 * FFprobe.accurateFPS
								+ Integer.valueOf(FFprobe.timecode2) * 60 * FFprobe.accurateFPS
								+ Integer.valueOf(FFprobe.timecode3) * FFprobe.accurateFPS
								+ Integer.valueOf(FFprobe.timecode4);				
					}						
				}
				else
				{					
					offset = 0;
				}
				
    			//Update lblTimecode
				sliderChange = true;
    			VideoPlayerUtils.getTimePoint(VideoPlayerCore.playerCurrentFrame);
				sliderChange = false;
			}	
		});
		
	}
	
	private static void updateCutMode() {
		
		lblSplitSec.setBounds(waveformScrollPane.getX() + waveformScrollPane.getWidth() - 6, caseInternalTc.getY() + 2, lblSplitSec.getPreferredSize().width, 16);
		splitValue.setBounds(lblSplitSec.getX() - splitValue.getWidth() - 2, caseInternalTc.getY() + 2, 34, 16);
		
		if (comboMode.getSelectedItem().equals(Main.language.getProperty("splitMode")) && (VideoPlayerMultiCuts.cutSegments.isEmpty() || VideoPlayerMultiCuts.cutSegments.size() == 0))
		{
			splitValue.setVisible(true);
			lblSplitSec.setVisible(true);
			comboMode.setLocation(splitValue.getX() - comboMode.getWidth() - 4, caseInternalTc.getY() - 1);
			
			caseApplyCutToAll.setEnabled(true);
		}
		else
		{
			splitValue.setVisible(false);
			lblSplitSec.setVisible(false);
			comboMode.setLocation(waveformScrollPane.getX() + waveformScrollPane.getWidth() - comboMode.getWidth(), caseInternalTc.getY() - 1);	
			
			if (VideoPlayerMultiCuts.cutSegments.isEmpty() == false && (VideoPlayerMultiCuts.cutSegments.isEmpty() || VideoPlayerMultiCuts.cutSegments.size() == 0))
				caseApplyCutToAll.setEnabled(true);
		}
		
		lblMode.setBounds(comboMode.getX() - lblMode.getPreferredSize().width - 4, caseInternalTc.getY() + 3, lblMode.getPreferredSize().width, 16);
		
		waveformContainer.repaint();
	}
	
	private static void updateIconsPositions() {		
		
		caseVuMeter.setBounds(lblMode.getX() - caseVuMeter.getPreferredSize().width - 5, caseInternalTc.getY() - 2, caseVuMeter.getPreferredSize().width, 23);
		caseShowWaveform.setBounds(caseVuMeter.getX() - caseShowWaveform.getPreferredSize().width - 2, caseVuMeter.getY(), caseShowWaveform.getPreferredSize().width, 23);
		
		if (FFprobe.hasAudio)
		{
			caseShowThumbnails.setBounds(caseShowWaveform.getX() - caseShowThumbnails.getPreferredSize().width, caseShowWaveform.getY() + 2, caseShowThumbnails.getPreferredSize().width, 23);	
		}
		else
			caseShowThumbnails.setBounds(lblMode.getX() - caseVuMeter.getPreferredSize().width - 5, caseInternalTc.getY(), caseShowThumbnails.getPreferredSize().width, 23);
		
		if (casePlaySound.getX() + casePlaySound.getWidth() >= caseShowThumbnails.getX())
		{
			caseShowThumbnails.setBounds(caseInternalTc.getX(), caseInternalTc.getY() + caseInternalTc.getHeight() + 2, caseShowThumbnails.getPreferredSize().width, 23);
			caseShowWaveform.setBounds(caseShowThumbnails.getX() + caseShowThumbnails.getWidth(), caseShowThumbnails.getY() - 2, caseShowWaveform.getPreferredSize().width, 23);
			caseVuMeter.setBounds(caseShowWaveform.getX() + caseShowWaveform.getWidth() + 4, caseShowWaveform.getY(), caseVuMeter.getPreferredSize().width, 23);
		}
		
		if (casePlaySound.getX() + casePlaySound.getWidth() >= lblMode.getX())
		{
			lblMode.setBounds(caseVuMeter.getX() + caseVuMeter.getWidth() + 4, caseInternalTc.getY() + caseInternalTc.getHeight() + 4, lblMode.getPreferredSize().width, 16);
			comboMode.setLocation(lblMode.getX() + lblMode.getWidth() + 4, lblMode.getY() - 3);	
			
			splitValue.setBounds(comboMode.getX() + comboMode.getWidth() + 2, comboMode.getY() + 3, 34, 16);
			lblSplitSec.setBounds(splitValue.getX() + splitValue.getWidth() + 2, lblMode.getY(), lblSplitSec.getPreferredSize().width, 16);
		}
	}
	
	public static void resizeAll() {
					
		if (Main.doNotLoadImage == false)	
		{
			//Clear the buffer
			if (VideoPlayerCore.bufferedFrames.size() > 0)
			{			
				VideoPlayerCore.bufferedFrames.clear();
			}
			
			isPiping = false;
						
			if (Main.btnStart.getText().equals(Main.language.getProperty("btnPauseFunction"))
			|| Main.btnStart.getText().equals(Main.language.getProperty("btnResumeFunction"))
			|| Main.btnStart.getText().equals(Main.language.getProperty("btnStopRecording"))
			|| (Main.btnStart.isEnabled() == false && Main.comboFonctions.getSelectedItem().toString().equals("functionSubtitles")))
			{
				isPiping = true;				
				setPlayerButtons(false);
			}
			
			//Players 		
			double ratio = FFprobe.imageRatio;
			if (Main.caseRotate.isSelected() && (Main.comboRotate.getSelectedIndex() == 1 || Main.comboRotate.getSelectedIndex() == 2))
			{
				ratio = (double) FFprobe.imageHeight / FFprobe.imageWidth;
			}
							
			//CaseForceDAR
			if (Main.caseForcerDAR.isSelected())
			{
				if (Main.comboDAR.getSelectedItem().toString().contains(":"))
				{
					String s[] = Main.comboDAR.getSelectedItem().toString().split(":");
					
					ratio = (double) Integer.parseInt(s[0]) / Integer.parseInt(s[1]);
				}
				else
					ratio = Float.parseFloat(Main.comboDAR.getSelectedItem().toString());
			}
			else if (Main.comboResolution.getSelectedItem().toString().equals(Main.language.getProperty("source")) == false && Main.btnNoUpscale.isSelected() == false
			&& Main.comboResolution.getSelectedItem().toString().contains("x")
			&& Main.comboResolution.getSelectedItem().toString().contains("AI") == false)
			{
				String s[] = Main.comboResolution.getSelectedItem().toString().split("x");		
				ratio = (double) Integer.parseInt(s[0]) / Integer.parseInt(s[1]);
			}
			else if (Main.caseEnableCrop.isSelected() && isPiping)
			{			
				ratio = (double) Integer.parseInt(Main.textCropWidth.getText()) / Integer.parseInt(Main.textCropHeight.getText());
			}
			
			int maxWidth = Main.frame.getWidth() - 40 - Main.grpChooseFiles.getWidth() * 2;
			
			if (fullscreenPlayer)
			{
				maxWidth = graphicsDevice.getFullScreenWindow().getWidth();
			}
			
			int maxHeight = (int) (Main.frame.getHeight() - (Main.topPanel.getHeight() + Main.statusBar.getHeight()) - 40);
			if (fileDuration <= 40 && Main.caseEnableSequence.isSelected() == false || isPiping) //Image
			{
				maxHeight = Main.frame.getHeight() - (Main.grpChooseFiles.getY() + 8) - (Main.frame.getHeight() - (Main.grpProgression.getY() + Main.grpProgression.getHeight()));
			}			
			
			if (fullscreenPlayer)
			{
				maxHeight = graphicsDevice.getFullScreenWindow().getHeight();
			}
			
			int width = (int) (maxHeight * ratio);
			int height = (int) (maxWidth / ratio);	
						
			if (width <= maxWidth)
			{								
				player.setSize(width, maxHeight);
			}
			else							
				player.setSize(maxWidth, height);
			
			if (fullscreenPlayer == false && Main.frame.getHeight() - player.getHeight() < 230 && (fileDuration > 40 || Main.caseEnableSequence.isSelected()))
			{
				int p = 230 - (Main.frame.getHeight() - player.getHeight());				
				player.setSize((int) (player.getWidth() - (double) p * ratio), player.getHeight() - p);
			}
			
			int y = Main.frame.getHeight() / 2 - player.getHeight() / 2 - 68;
			
			if (fileDuration <= 40 && Main.caseEnableSequence.isSelected() == false || isPiping || Main.inputDeviceIsRunning) //Image
			{			
				y = Main.frame.getHeight() / 2 - player.getHeight() / 2;
			}			
			
			if (fullscreenPlayer)
			{
				player.setLocation(graphicsDevice.getFullScreenWindow().getWidth() / 2 - player.getWidth() / 2, graphicsDevice.getFullScreenWindow().getHeight() / 2 - player.getHeight() / 2);
			}
			else
			{
				player.setLocation((Main.frame.getWidth() - player.getSize().width) / 2, y);
			}

			//IMPORTANT video canvas must be a multiple of 4!
			player.setSize(player.getWidth() - (player.getWidth() % 4), player.getHeight() - (player.getHeight() % 4));
								
			//Define bufferSize
			if (player.getWidth() != 0 && player.getHeight() != 0)
			{
				VideoPlayerCore.maxBufferedFrames = (int) ((double) (Main.availableMemory / 3) / (player.getWidth() * player.getHeight() * 3));
			}
			
			Main.playerRatio = (float) FFprobe.imageWidth / player.getWidth();
			
			int thumbsHeight = caseShowThumbnails.isSelected() && caseShowThumbnails.isVisible() ? 28 : 0;
			
			//Sliders
			waveformScrollPane.setBounds(Main.grpChooseFiles.getWidth() + 20, player.getY() + player.getHeight() + 26 + thumbsHeight, Main.frame.getWidth() - 40 - Main.grpChooseFiles.getWidth() * 2, 40 + waveformScrollPane.getHorizontalScrollBar().getHeight());
						
			waveformContainer.setSize(waveformScrollPane.getWidth() * waveformZoom, waveformScrollPane.getHeight() - waveformScrollPane.getHorizontalScrollBar().getHeight());
			waveformContainer.setPreferredSize(new Dimension(waveformContainer.getWidth(), waveformContainer.getHeight()));

			//Waveforms
			if (fullscreenPlayer == false && isPiping == false && Main.btnStart.getText().equals(Main.language.getProperty("btnPauseFunction")) == false && Main.list.getSize() > 0 && VideoPlayerUtils.addWaveform.isAlive() == false)
			{	
				VideoPlayerUtils.generateWaveform(false);				 					
			}
			
			//Thumbnails
			thumbnails.setBounds(Main.grpChooseFiles.getWidth() + 20,  player.getY() + player.getHeight() + 26, waveformScrollPane.getWidth(), thumbsHeight);
	        thumbnails.repaint();
			
			if (VideoPlayerCore.playerCurrentFrame <= 1)
			{
				cursorWaveform.setLocation(0, 0);
				cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
			}
			else
			{
				if (cursorWaveform.getX() > waveformContainer.getWidth())
				{
					cursorWaveform.setLocation(waveformContainer.getWidth(), 0);
					cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
				}
				else
				{
					cursorWaveform.setLocation((int) Math.floor((double) (waveformContainer.getSize().width * VideoPlayerCore.playerCurrentFrame) / totalFrames), 0);
					cursorHead.setLocation(cursorWaveform.getX() - 5, cursorWaveform.getY());
				}
			}
			
			cursorCurrentFrame.setLocation(cursorWaveform.getX(), cursorWaveform.getY());

			if (isPiping == false)
			{
				try { //Might fail loading
					
					VideoPlayerUtils.setMarkers();
					
				} catch (Exception ignored) {}
			}
			
			//lblTimecode & lblDuration
			lblPosition.setBounds(waveformScrollPane.getX(), waveformScrollPane.getY() - 22 - thumbsHeight, waveformScrollPane.getWidth(), 16);
			lblDuration.setBounds(waveformScrollPane.getX(), lblPosition.getY(), waveformScrollPane.getWidth(), 16); 
									
			//grpSubtitles
			if (Main.caseAddSubtitles.isSelected())
			{						    		
				if (Integer.parseInt(Main.textSubsWidth.getText()) >= FFprobe.imageWidth)
				{
					Main.subsCanvas.setBounds(0, 0, player.getWidth(), (int) (player.getHeight() + (double) Integer.parseInt(Main.textSubtitlesPosition.getText()) / ( (double) FFprobe.imageHeight / player.getHeight())));
				}
				else
				{
					Main.subsCanvas.setSize((int) ((double) Integer.parseInt(Main.textSubsWidth.getText()) / ( (double) FFprobe.imageHeight / player.getHeight())),
				    		(int) (player.getHeight() + (double) Integer.parseInt(Main.textSubtitlesPosition.getText()) / ( (double) FFprobe.imageHeight / player.getHeight())));	
					
					Main.subsCanvas.setLocation((player.getWidth() - Main.subsCanvas.getWidth()) / 2, 0);
				}			
			}
			
			if (RecordInputDevice.comboInputVideo != null && RecordInputDevice.comboInputVideo.getSelectedIndex() > 0)
			{
				Main.caseAddWatermark.setSelected(true);
			}
			
			//grpWatermark
			if (Main.caseAddWatermark.isSelected()
			&& Main.btnStart.getText().equals(Main.language.getProperty("btnPauseFunction")) == false
			&& Main.btnStart.getText().equals(Main.language.getProperty("btnStopRecording")) == false)
			{				
				VideoPlayerOverlay.loadWatermark(Integer.parseInt(Main.textWatermarkSize.getText()));
				if (Main.watermarkPreset != null)
				{
					Main.logo.setLocation((int) Math.round(Integer.valueOf(Main.textWatermarkPosX.getText()) / Main.playerRatio), (int) Math.round(Integer.valueOf(Main.textWatermarkPosY.getText()) / Main.playerRatio));
				}
			}
			
			//grpCrop
			Main.frameCropX = player.getLocation().x;
			Main.frameCropY = player.getLocation().y;
			if (Main.caseEnableCrop.isSelected())
			{
				Main.selection.setLocation((int) Math.round(Integer.valueOf(Main.textCropPosX.getText()) / Main.playerRatio), (int) Math.round(Integer.valueOf(Main.textCropPosY.getText()) / Main.playerRatio));
				int w = (int) Math.round((double)  (Integer.valueOf(Main.textCropWidth.getText()) * player.getHeight()) / FFprobe.imageHeight);
				int h = (int) Math.round((double)  (Integer.valueOf(Main.textCropHeight.getText()) * player.getHeight()) / FFprobe.imageHeight);
				
				if (w > player.getWidth())
					w = player.getWidth();
				
				if (h > player.getHeight())
					h = player.getHeight();
				
				Main.selection.setSize(w , h);	
			}
			else
			{
				//Important
				Main.selection.setBounds(player.getWidth() / 4, player.getHeight() / 4, player.getWidth() / 2, player.getHeight() / 2);	
				Main.anchorRight = Main.selection.getLocation().x + Main.selection.getWidth();
				Main.anchorBottom = Main.selection.getLocation().y + Main.selection.getHeight();
			}
			
			//grpOverlay
			if (Main.windowDrag)
			{				
				if (Main.caseAddTimecode.isSelected() || Main.caseShowTimecode.isSelected())
				{
					Main.timecode.setLocation((int) Math.round(Integer.valueOf(Main.textTcPosX.getText()) / Main.playerRatio), (int) Math.round(Integer.valueOf(Main.textTcPosY.getText()) / Main.playerRatio));
					Main.tcLocX = Main.timecode.getLocation().x;
					Main.tcLocY = Main.timecode.getLocation().y;			
				}
				if (Main.caseAddText.isSelected() || Main.caseShowFileName.isSelected())
				{
					Main.fileName.setLocation((int) Math.round(Integer.valueOf(Main.textNamePosX.getText()) / Main.playerRatio), (int) Math.round(Integer.valueOf(Main.textNamePosY.getText()) / Main.playerRatio));
					Main.fileLocX = Main.fileName.getLocation().x;
					Main.fileLocY = Main.fileName.getLocation().y;
				}
			}
						
			btnPrevious.setBounds(player.getLocation().x + player.getSize().width / 2 - 21 - 4, waveformScrollPane.getY() + waveformContainer.getHeight() + 10, 22, 21);		
			btnNext.setBounds(player.getLocation().x + player.getSize().width / 2 + 4, btnPrevious.getLocation().y, 22, 21);		
			btnPlay.setBounds(btnPrevious.getLocation().x - 22 - 4, btnPrevious.getLocation().y, 22, 21);				
			btnStop.setBounds(btnNext.getLocation().x + btnNext.getSize().width + 4, btnNext.getLocation().y, 22, 21);	
			btnMarkIn.setBounds(btnPlay.getLocation().x - 22 - 4, btnPlay.getLocation().y, 22, 21);				
			btnGoToIn.setBounds(btnMarkIn.getLocation().x - 22 - 4, btnMarkIn.getLocation().y, 22, 21);				
			btnMarkOut.setBounds(btnStop.getLocation().x + btnStop.getSize().width + 4, btnStop.getLocation().y, 22, 21);				
			btnGoToOut.setBounds(btnMarkOut.getLocation().x + btnMarkOut.getSize().width + 4, btnMarkOut.getLocation().y, 22, 21);		
			btnEdit.setBounds(btnGoToOut.getLocation().x + btnGoToOut.getSize().width + 4, btnGoToOut.getLocation().y, 22, 21);
			btnReset.setBounds(btnGoToIn.getLocation().x - 22 - 4, btnGoToIn.getLocation().y, 22, 21);
			
			if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) || ImageSequence.caseEnableSequence.isSelected())
			{
				panelForButtons.setBounds(btnPlay.getX(), btnPlay.getY(), (btnStop.getX() + btnStop.getWidth()) - btnPlay.getX(), 21);			
			}
			else
				panelForButtons.setBounds(btnReset.getX() - 4, btnPlay.getY(), (btnEdit.getX() + btnEdit.getWidth()) - btnReset.getX() + 8, 21);
			
			showFPS.setBounds(player.getX() + player.getWidth() / 2, player.getY() - 18, player.getWidth() / 2, showFPS.getPreferredSize().height);
			comboPlayerQuality.setLocation(player.getX() + (player.getWidth() - comboPlayerQuality.getWidth()) / 2, player.getY() - 18);
			showScale.setBounds(player.getX(), showFPS.getY(), (comboPlayerQuality.getX() - player.getX()), showScale.getPreferredSize().height);
			comboAudioTrack.setBounds(7, (waveformContainer.getHeight() / 2) - 8, 40, 16);

			if (showScale.getY() < Main.topPanel.getHeight() || FFprobe.audioOnly || VideoPlayerCore.videoPath == null || Main.frame.getSize().width <= 654 || fullscreenPlayer)
			{
				showScale.setVisible(false);
			}
			else if (Main.comboFonctions.getSelectedItem().equals(Main.language.getProperty("functionSubtitles")) == false && Main.list.getSize() > 0 && isPiping == false && Settings.btnDisableVideoPlayer.isSelected() == false)
			{
				showScale.setVisible(true);
			}
			
			showScale.repaint();
			showFPS.repaint();
			
			//Group boxes
			caseInH.setBounds(waveformScrollPane.getX() - 2, btnPrevious.getY(), 21, 21);
			caseInM.setBounds(caseInH.getX() + caseInH.getWidth(), caseInH.getY(), 21, 21);
			caseInS.setBounds(caseInM.getX() + caseInM.getWidth(), caseInH.getY(), 21, 21);
			caseInF.setBounds(caseInS.getX() + caseInS.getWidth(), caseInH.getY(), 21, 21);		
			caseOutH.setBounds(waveformScrollPane.getX() + waveformScrollPane.getWidth() - 21 * 4, caseInH.getY(), 21, 21);
			caseOutM.setBounds(caseOutH.getX() + caseOutH.getWidth(), caseOutH.getY(), 21, 21);
			caseOutS.setBounds(caseOutM.getX() + caseOutM.getWidth(), caseOutH.getY(), 21, 21);
			caseOutF.setBounds(caseOutS.getX() + caseOutS.getWidth(), caseOutH.getY(), 21, 21);
		
			caseInternalTc.setBounds(caseInH.getX() - 2, btnPrevious.getY() + btnPrevious.getHeight() + 6, caseInternalTc.getPreferredSize().width, 23);	
			
			if (caseInternalTc.isVisible())
			{
				casePlaySound.setBounds(caseInternalTc.getX() + caseInternalTc.getWidth() + 4, caseInternalTc.getY(), casePlaySound.getPreferredSize().width, 23);
			}
			else
				casePlaySound.setBounds(caseInternalTc.getX(), caseInternalTc.getY(), casePlaySound.getPreferredSize().width, 23);
			
			//ComboMode position
			updateCutMode();	
			
			//Sliders
			sliderSpeed.setLocation(btnReset.getX() - sliderSpeed.getWidth() - 8, btnPrevious.getY() + 1);
			lblSpeed.setBounds(sliderSpeed.getX() - lblSpeed.getPreferredSize().width - 2, sliderSpeed.getY() + 2, lblSpeed.getPreferredSize().width, 16);			
			lblVolume.setLocation(btnEdit.getX() + btnEdit.getWidth() + 16, lblSpeed.getY());	
			
			if (Main.frame.getWidth() < 1320)
			{						
				sliderVolume.setBounds(lblVolume.getX() + lblVolume.getWidth() - lblVolume.getWidth(), sliderSpeed.getY(), sliderSpeed.getWidth(), 22);				
				caseApplyCutToAll.setLocation(lblPosition.getX() + waveformScrollPane.getWidth() / 2 - caseApplyCutToAll.getWidth(), lblPosition.getY() - 3);
			}
			else
			{
				sliderVolume.setBounds(lblVolume.getX() + lblVolume.getWidth() + 1, sliderSpeed.getY(), sliderSpeed.getWidth(), 22);				
				caseApplyCutToAll.setLocation(lblPosition.getX() + waveformScrollPane.getWidth() / 2 - caseApplyCutToAll.getWidth() / 2, lblPosition.getY() - 3);
			}
			
			//Icons positions
			updateIconsPositions();
						
			if (Main.windowDrag == false && VideoPlayerCore.videoPath != null && isPiping == false)
			{									
				if (VideoPlayerUtils.preview != null && fileDuration > 40)
					VideoPlayerUtils.preview = null;
				
				if (Main.inputDeviceIsRunning)
				{
					VideoPlayerCore.playerFreeze();
				}
				else if (fileDuration <= 40 && VideoPlayerCore.frameVideo == null)
				{
					VideoPlayerUtils.loadImage();
				}
				else if (btnPlay.isEnabled() && VideoPlayerCore.frameVideo == null)
				{			
					VideoPlayerCore.playerFreeze();
				}
			}	
			
			if (Main.list.getSize() == 0 || VideoPlayerCore.videoPath == null)
			{
				setPlayerButtons(false);
			}		
		}
		
		if (Main.caseAddTimecode.isSelected() || Main.caseShowTimecode.isSelected() || Main.caseAddText.isSelected() || Main.caseShowFileName.isSelected())
		{
			VideoPlayerOverlay.refreshTimecodeAndText();
		}
				
		Main.statusBar.setBounds(0, Main.frame.getHeight() - 23, Main.frame.getWidth(), 22);		
		Main.lblYears.setBounds(Main.frame.getWidth() - Main.lblYears.getPreferredSize().width - 17, Main.lblBy.getY(), Main.lblYears.getPreferredSize().width + 4, 15);
	}
}
