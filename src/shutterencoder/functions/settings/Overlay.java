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

package shutterencoder.functions.settings;

import java.awt.Component;
import java.awt.Font;
import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.JTextField;

import shutterencoder.functions.VideoEncoders;
import shutterencoder.functions.utils.FunctionUtils;
import shutterencoder.library.FFmpeg;
import shutterencoder.library.FFprobe;
import shutterencoder.ui.main.Main;
import shutterencoder.ui.others.RecordInputDevice;
import shutterencoder.ui.others.SubtitlesEmbed;
import shutterencoder.ui.videoplayer.VideoPlayerUI;
import shutterencoder.ui.videoplayer.VideoPlayerUtils;
import shutterencoder.utils.Utils;
import shutterencoder.ui.videoplayer.VideoPlayerCore;
import shutterencoder.ui.videoplayer.VideoPlayerOverlay;

public class Overlay extends Main {
	
	private static Map<String, String> fullNames;
	private static final Map<String, String> families = new HashMap<>();
	private static final Map<String, Integer> familyRank = new HashMap<>();

	public static String showTimecode(String filterComplex, String file, boolean videoPlayerCapture) {
				
		if ((Main.caseAddTimecode.isSelected() || Main.caseShowTimecode.isSelected() || Main.caseAddText.isSelected() || Main.caseShowFileName.isSelected()))
		{			
			//IMPORTANT RESET SCALING
			FFprobe.analyzedMedia = null;
			
			if (VideoPlayerCore.videoPath == null || lblCurrentEncoding.getText().equals(new File(VideoPlayerCore.videoPath).getName()) == false) //Do not process scaling if it's the first item
			{		
				//IMPORTANT RESET SCALING
				VideoPlayerCore.videoPath = null;
				
				float scale = 0.0f;
				if (FFprobe.previousImageWidth > 0)	
				{
					scale = ((float) FFprobe.imageWidth / FFprobe.previousImageWidth);

					if (scale != 0.0f)
					{
						//Display timecode
						if (Main.caseShowTimecode.isSelected() || Main.caseAddTimecode.isSelected())
						{
							Main.textTcSize.setText(String.valueOf(Math.round(Integer.parseInt(Main.textTcSize.getText()) * scale)));							
						}
						
						//Display text
						if (Main.caseShowFileName.isSelected() || Main.caseAddText.isSelected())
						{
							Main.textNameSize.setText(String.valueOf(Math.round(Integer.parseInt(Main.textNameSize.getText()) * scale)));
						}

						VideoPlayerUI.resizeAll();
					}
				}
			}
			
			String tc1 = FFprobe.timecode1;
			String tc2 = FFprobe.timecode2;
			String tc3 = FFprobe.timecode3;
			String tc4 = FFprobe.timecode4;
						 
			if (Main.caseAddTimecode.isSelected() && Main.TC1.getText().isEmpty() == false && Main.TC2.getText().isEmpty() == false && Main.TC3.getText().isEmpty() == false && Main.TC4.getText().isEmpty() == false)
			{			
				tc1 = Main.TC1.getText();
				tc2 = Main.TC2.getText();			
				tc3 = Main.TC3.getText();		    
				tc4 = Main.TC4.getText();			
			}
			else if (Main.caseShowTimecode.isSelected() && FFprobe.timecode1.equals("") == false)
			{							
				float tcH = Integer.parseInt(tc1) * 3600 * FFprobe.currentFPS;
				float tcM = Integer.parseInt(tc2) * 60 * FFprobe.currentFPS;
				float tcS = Integer.parseInt(tc3) * FFprobe.currentFPS;
				
				float timeIn = (Integer.parseInt(VideoPlayerUI.caseInH.getText()) * 3600 + Integer.parseInt(VideoPlayerUI.caseInM.getText()) * 60 + Integer.parseInt(VideoPlayerUI.caseInS.getText())) * FFprobe.currentFPS + Integer.parseInt(VideoPlayerUI.caseInF.getText());

				float offset = timeIn + tcH + tcM + tcS + Integer.parseInt(tc4);

				if (offset < 0)
					offset = 0;
				
				DecimalFormat formatter = new DecimalFormat("00");	
				
				tc1 = formatter.format(Math.floor(offset / FFprobe.currentFPS / 3600));
				tc2 = formatter.format(Math.floor(offset / FFprobe.currentFPS / 60) % 60);
				tc3 = formatter.format(Math.floor(offset / FFprobe.currentFPS) % 60);    		
				tc4 = formatter.format(Math.round(offset % FFprobe.currentFPS));
			}	
			
			if (videoPlayerCapture)
			{		
				if (Main.caseShowTimecode.isSelected())
				{
					tc1 = FFprobe.timecode1;
					tc2 = FFprobe.timecode2;
					tc3 = FFprobe.timecode3;
					tc4 = FFprobe.timecode4;
				}
				
				DecimalFormat formatter = new DecimalFormat("00");					
												
				float tcH = Integer.parseInt(tc1) * 3600 * FFprobe.currentFPS;
				float tcM = Integer.parseInt(tc2) * 60 * FFprobe.currentFPS;
				float tcS = Integer.parseInt(tc3) * FFprobe.currentFPS;
				
				float timeIn = (Integer.parseInt(VideoPlayerUI.caseInH.getText()) * 3600 + Integer.parseInt(VideoPlayerUI.caseInM.getText()) * 60 + Integer.parseInt(VideoPlayerUI.caseInS.getText())) * FFprobe.currentFPS + Integer.parseInt(VideoPlayerUI.caseInF.getText());

				//NTSC framerate
				if (Main.caseShowTimecode.isSelected())
				{
					timeIn = 0;
				}
												
				double currentTime = Timecode.setNTSCtimecode(VideoPlayerCore.playerCurrentFrame);
				double offset = (currentTime - timeIn) + tcH + tcM + tcS + Integer.parseInt(tc4);

				if (offset < 0)
					offset = 0;
				
				tc1 = formatter.format(Math.floor(offset / FFprobe.currentFPS / 3600));
				tc2 = formatter.format(Math.floor(offset / FFprobe.currentFPS / 60) % 60);
				tc3 = formatter.format(Math.floor(offset / FFprobe.currentFPS) % 60);    		
				tc4 = formatter.format(Math.floor(offset % FFprobe.currentFPS));
			}
			
			String rate = String.valueOf(FFprobe.currentFPS);
			if (caseConform.isSelected())
			{
				rate = comboFPS.getSelectedItem().toString().replace(",", ".");
			}
			else if (caseForcerDesentrelacement.isSelected() && lblTFF.getText().contains("x2"))
			{
				rate = String.valueOf(FFprobe.currentFPS * 2);
			}
			
			String overlayFont = "fontfile='" + Utils.getFilterPath(new File(findFont(comboOverlayFont.getSelectedItem().toString()))) + "'";
			
			float imageRatio = 1.0f;
			
			int ow = FFprobe.imageWidth;  
			
			if (comboFonctions.getSelectedItem().toString().equals("DVD") == false && comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
			{
				if (comboResolution.getSelectedItem().toString().contains("%"))
				{
					double value = (double) Integer.parseInt(comboResolution.getSelectedItem().toString().replace("%", "")) / 100;
					
					ow = (int) Math.round(ow * value);
				}					
				else if (comboResolution.getSelectedItem().toString().contains("x"))
				{
					if (comboResolution.getSelectedItem().toString().contains("AI"))
					{
						if (Main.comboResolution.getSelectedItem().toString().contains("2x"))
						{
							ow = (int) Math.round(ow * 2);
						}
						else
						{
							ow = (int) Math.round(ow * 4);
						}
					}
					else
					{
						String s[] = comboResolution.getSelectedItem().toString().split("x");					
			        	ow = Integer.parseInt(s[0]); 
					}
				}
				else if (comboResolution.getSelectedItem().toString().contains(":"))
				{
					String s[] = comboResolution.getSelectedItem().toString().split(":");
					
					if (s[0].equals("auto"))
					{
						ow = Math.round(FFprobe.imageHeight / Integer.parseInt(s[1]));
					}
					else if (s[1].equals("auto"))
					{
						ow = Math.round(FFprobe.imageWidth / Integer.parseInt(s[0]));
					}
					else //ratio like 1:4 etc...
					{
						ow = Integer.parseInt(s[1]);
					}
				}

	        	if (VideoEncoders.setScalingFirst())
				{
	        		imageRatio = (float) FFprobe.imageWidth / ow;
				}
			}
			
			int xOffset = 0;
			int yOffset = 0;
			
			if (Main.caseEnableCrop.isSelected())
			{
				xOffset = Integer.parseInt(Main.textCropPosX.getText());
				yOffset = Integer.parseInt(Main.textCropPosY.getText());
			}
			
	      	if (Main.caseShowFileName.isSelected())
	      	{
	      		if (filterComplex != "") filterComplex += ",";
	      			filterComplex += "drawtext=" + overlayFont + ":text='" + file + "':r=" + rate + ":x=" + Math.round((Integer.parseInt(Main.textNamePosX.getText()) - xOffset) / imageRatio) + ":y=" + Math.round((Integer.parseInt(Main.textNamePosY.getText()) - yOffset) / imageRatio) + ":fontcolor=0x" + Main.foregroundHex + Main.foregroundNameAlpha + ":fontsize=" + Math.round(Integer.parseInt(Main.textNameSize.getText()) / imageRatio) + ":box=1:boxcolor=0x" + Main.backgroundHex + Main.backgroundNameAlpha;
	      	}
	      	
	      	if (Main.caseAddText.isSelected())
	      	{
	      		String text = FunctionUtils.setPrefixSuffix(Main.overlayText.getText(), true);						
					      		
	      		if (filterComplex != "") filterComplex += ",";
	      			filterComplex += "drawtext=" + overlayFont + ":text='" + text + "':r=" + rate + ":x=" + Math.round((Integer.parseInt(Main.textNamePosX.getText()) - xOffset) / imageRatio) + ":y=" + Math.round((Integer.parseInt(Main.textNamePosY.getText()) - yOffset) / imageRatio) + ":fontcolor=0x" + Main.foregroundHex + Main.foregroundNameAlpha + ":fontsize=" + Math.round(Integer.parseInt(Main.textNameSize.getText()) / imageRatio) + ":box=1:boxcolor=0x" + Main.backgroundHex + Main.backgroundNameAlpha;
	      	}
	      	
		   	if ((Main.caseAddTimecode.isSelected() || Main.caseShowTimecode.isSelected()))
		   	{
		   		String dropFrame = ":";
		   		if (FFprobe.dropFrameTC.equals(":") == false && (FFprobe.currentFPS == 29.97f || FFprobe.currentFPS == 59.94f))
		   		{
		   			dropFrame = ";";
		   		}
		        
		   		if (Main.caseConform.isSelected())
		   		{
		   			if (Main.comboFPS.getSelectedItem().toString().equals("29,97") || Main.comboFPS.getSelectedItem().toString().equals("59,94"))
		   			{
		   				dropFrame = ";";
		   			}
		   			else 
		   				dropFrame = ":";
		   		}
		   			
		   		if (filterComplex != "") filterComplex += ",";
		   		
		   		if (Main.caseAddTimecode.isSelected() && Main.lblTimecode.getText().equals(Main.language.getProperty("lblFrameNumber")))
		   		{
		   			String startNumber = String.format("%.0f", Integer.parseInt(tc1) * 3600 * FFprobe.currentFPS + Integer.parseInt(tc2) * 60 * FFprobe.currentFPS + Integer.parseInt(tc3) * FFprobe.currentFPS + Integer.parseInt(tc4));
		   			filterComplex += "drawtext=" + overlayFont + ":text='%{frame_num}': start_number=" + startNumber + ":x=" + Math.round((Integer.parseInt(Main.textTcPosX.getText()) - xOffset) / imageRatio) + ":y=" + Math.round((Integer.parseInt(Main.textTcPosY.getText()) - yOffset) / imageRatio) + ":fontcolor=0x" + Main.foregroundHex + Main.foregroundTcAlpha + ":fontsize=" + Math.round(Integer.parseInt(Main.textTcSize.getText()) / imageRatio) + ":box=1:boxcolor=0x" + Main.backgroundHex + Main.backgroundTcAlpha;
		   		}
		   		else
		   			filterComplex += "drawtext=" + overlayFont + ":timecode='" + tc1 + "\\:" + tc2 + "\\:" + tc3 + "\\" + dropFrame + tc4 + "':r=" + rate + ":x=" + Math.round((Integer.parseInt(Main.textTcPosX.getText()) - xOffset) / imageRatio) + ":y=" + Math.round((Integer.parseInt(Main.textTcPosY.getText()) - yOffset) / imageRatio) + ":fontcolor=0x" + Main.foregroundHex + Main.foregroundTcAlpha + ":fontsize=" + Math.round(Integer.parseInt(Main.textTcSize.getText()) / imageRatio) + ":box=1:boxcolor=0x" + Main.backgroundHex + Main.backgroundTcAlpha + ":tc24hmax=1";	      
		   	}   
		}
		
		return filterComplex;
	}

	public static String setSubtitles(boolean limitToFHD, String file) {
				
		//Auto add subs
		if (caseAddSubtitles.isSelected())
		{
			caseAddSubtitles.setEnabled(true);
			Main.fileList.setSelectedValue(file, true);
			
			if (Main.subtitlesBurn)
			{
				autoBurn = true;
			}
			else
				autoEmbed = true;
			
			String ext = file.substring(file.lastIndexOf("."));
											
			if (new File(file.replace(ext, ".srt")).exists()
			|| new File (file.replace(ext, ".vtt")).exists()
			|| new File (file.replace(ext, ".ass")).exists()
			|| new File (file.replace(ext, ".ssa")).exists()
			|| new File (file.replace(ext, ".scc")).exists()
			|| comboSubsSource.getSelectedIndex() != 0)
			{
				FunctionUtils.addSubtitles(false);
				if (VideoPlayerUtils.loadImageThread != null)
				{
					try {
						VideoPlayerUtils.loadImageThread.join();
					} catch (InterruptedException e) {
					    Thread.currentThread().interrupt();
					}			
				}	
				FunctionUtils.addSubtitles(true);
			}
									
			autoBurn = false;
			autoEmbed = false;
			caseAddSubtitles.setEnabled(false);
		
			try {
				FFmpeg.runProcess.join();
			} catch (InterruptedException e) {
			    Thread.currentThread().interrupt();
			}
		}
		
    	if (caseAddSubtitles.isSelected() && subtitlesBurn)
    	{    	
    		String subtitlesPath = Utils.getFilterPath(Main.subtitlesFilePath);
			
			String fileName = Main.subtitlesFilePath.getName();
    		
			if (fileName.endsWith(".srt") || fileName.endsWith(".vtt"))
    		{	
				String background = "" ;
				if (Main.lblSubsBackground.getText().equals(Main.language.getProperty("lblBackgroundOn")))
					background = ",BorderStyle=4,BackColour=&H" + Main.subsAlpha + Main.subsHex2 + "&,Outline=0";
				else
					background = ",Outline=" + Main.outline + ",OutlineColour=&H" + Main.subsAlpha + Main.subsHex2 + "&";
				
				//Bold
				if (Main.btnG.getForeground().equals(Utils.themeColor))
					background += ",Bold=1";
				
				//Italic
				if (Main.btnI.getForeground().equals(Utils.themeColor))
					background += ",Italic=1";
				
				String i[] = FFprobe.imageResolution.split("x"); 
								
				if (limitToFHD || comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
				{
					String s[] = "1920x1080".split("x");		
					
					if (comboResolution.getSelectedItem().toString().contains("%"))
					{
						double value = (double) Integer.parseInt(comboResolution.getSelectedItem().toString().replace("%", "")) / 100;
						
						s[0] = String.valueOf(Math.round(Integer.parseInt(s[0]) * value));
						s[1] = String.valueOf(Math.round(Integer.parseInt(s[1]) * value));
					}
					else if (comboResolution.getSelectedItem().toString().contains("x"))				
					{
						s = comboResolution.getSelectedItem().toString().split("x");
					}
					
					int iw = Integer.parseInt(i[0]);
					int ih = Integer.parseInt(i[1]);
					int ow = 0;
					int oh = 0;
					
					if (comboResolution.getSelectedItem().toString().contains(":"))
					{
						s = comboResolution.getSelectedItem().toString().split(":");
						
						if (s[0].equals("auto"))
						{
							oh = Integer.parseInt(s[1]);
							ow = Math.round(FFprobe.imageWidth * oh / FFprobe.imageHeight);
									
						}
						else if (s[1].equals("auto"))
						{
							ow = Integer.parseInt(s[0]);
							oh = Math.round(FFprobe.imageHeight * ow / FFprobe.imageWidth);
						}
						else //ratio like 1:4 etc...
						{
							ow = Math.round(FFprobe.imageWidth / Integer.parseInt(s[1]));
							oh = Math.round(FFprobe.imageHeight / Integer.parseInt(s[1]));
						}
					}
					else
					{
						ow = Integer.parseInt(s[0]);
						oh = Integer.parseInt(s[1]); 
					}
					
					int width = Math.round((float) Integer.parseInt(Main.textSubsWidth.getText()) / ((float) iw/ow));	        		        	
					int height = Math.round((float) (ih + Integer.parseInt(Main.textSubtitlesPosition.getText())) / ((float) ih/oh));
															
					return " -f lavfi" + InputAndOutput.inPoint + " -i " + '"' + "color=black@0.0:r=" + getSubtitlesFramerate(FFprobe.currentFPS) + ",format=rgba,scale=" + width + ":" + height + ",subtitles=" + "'" + subtitlesPath + "':alpha=1:force_style='FontName=" + Main.comboSubsFont.getSelectedItem().toString() + ",FontSize=" + Main.textSubsSize.getText() + ",PrimaryColour=&H" + Main.subsHex + "&" + background + "'" + '"';
				}		
				else
				{					
					int fontSize = Integer.parseInt(Main.textSubsSize.getText());
					int height = Integer.parseInt(Main.textSubtitlesPosition.getText());
					
					if (Main.caseEnableCrop.isSelected())
					{
						int ih = Integer.parseInt(i[1]);
						int oh = Integer.parseInt(Main.textCropHeight.getText());
						height -= Integer.parseInt(Main.textCropPosY.getText());
						fontSize = (int) ((float) fontSize * ((float) ih/oh));
					}
										
					return " -f lavfi" + InputAndOutput.inPoint + " -i " + '"' + "color=black@0.0:r=" + getSubtitlesFramerate(FFprobe.currentFPS) + ",format=rgba,scale=" + Main.textSubsWidth.getText() + ":" + i[1] + "+" + height + ",subtitles=" + "'" + subtitlesPath + "':alpha=1:force_style='FontName=" + Main.comboSubsFont.getSelectedItem().toString() + ",FontSize=" + fontSize + ",PrimaryColour=&H" + Main.subsHex + "&" + background + "'" + '"';		
				}
			}
			else // ASS or SSA
			{
				String i[] = FFprobe.imageResolution.split("x");
				Main.textSubsWidth.setText(i[0]); //IMPORTANT
				
				if (comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
				{
					String s[] = FFprobe.imageResolution.split("x");
					
					if (comboResolution.getSelectedItem().toString().contains("%"))
					{
						double value = (double) Integer.parseInt(comboResolution.getSelectedItem().toString().replace("%", "")) / 100;
						
						s[0] = String.valueOf(Math.round(Integer.parseInt(s[0]) * value));
						s[1] = String.valueOf(Math.round(Integer.parseInt(s[1]) * value));
					}
					else					
					{
						if (comboResolution.getSelectedItem().toString().contains("AI"))
	    				{
	    					if (Main.comboResolution.getSelectedItem().toString().contains("2x"))
	    					{
	    						s[0] = String.valueOf(Math.round(Integer.parseInt(s[0]) * 2));
	    						s[1] = String.valueOf(Math.round(Integer.parseInt(s[1]) * 2));
	    					}
	    					else
	    					{
	    						s[0] = String.valueOf(Math.round(Integer.parseInt(s[0]) * 4));
	    						s[1] = String.valueOf(Math.round(Integer.parseInt(s[1]) * 4));
	    					}
	    				}
	    				else
	    					s = comboResolution.getSelectedItem().toString().split("x");
					}	
					
					int iw = Integer.parseInt(i[0]);
		        	int ih = Integer.parseInt(i[1]);
		        	int ow = 0;
		        	int oh = 0;
		        	
		        	if (comboResolution.getSelectedItem().toString().contains(":"))
					{
						s = comboResolution.getSelectedItem().toString().split(":");
						
						if (s[0].equals("auto"))
						{
							ow = Math.round(FFprobe.imageHeight / Integer.parseInt(s[1]));
						}
						else if (s[1].equals("auto"))
						{
							ow = Math.round(FFprobe.imageWidth / Integer.parseInt(s[0]));
						}
						else //ratio like 1:4 etc...
						{
							ow = Integer.parseInt(s[1]);
						}
					}
		        	else
		        	{
		        		ow = Integer.parseInt(s[0]);
			        	oh = Integer.parseInt(s[1]);
		        	}
		        	
		        	int width = Math.round((float) Integer.parseInt(Main.textSubsWidth.getText()) / ((float) iw/ow));	        		        	
		        	int height = Math.round((float) (ih + Integer.parseInt(Main.textSubtitlesPosition.getText())) / ((float) ih/oh));
		        	
		        	return " -f lavfi" + InputAndOutput.inPoint + " -i " + '"' + "color=black@0.0:r=" + getSubtitlesFramerate(FFprobe.currentFPS) + ",format=rgba,scale=" + width + ":" + height + ",subtitles=" + "'" + subtitlesPath + "':alpha=1" + '"';
				}
				else
					return " -f lavfi" + InputAndOutput.inPoint + " -i " + '"' + "color=black@0.0:r=" + getSubtitlesFramerate(FFprobe.currentFPS) + ",format=rgba,scale=" + i[0] + ":" + i[1] + ",subtitles=" + "'" + subtitlesPath + "':alpha=1" + '"';
			}
		}
		else if (caseAddSubtitles.isSelected() && subtitlesBurn == false)
    	{	
			String subsFiles = "";
			for (Component c : SubtitlesEmbed.frame.getContentPane().getComponents())
			{			
				if (c instanceof JTextField)
				{
					if (((JTextField) c).getText().equals(language.getProperty("aucun")) == false)
					{
						subsFiles += InputAndOutput.inPoint + " -i " + '"' +  ((JTextField) c).getText() + '"';
					}
				}
			}
			
    		return subsFiles;
    	}
	
    	return "";
	}
	
	public static String getSubtitlesFramerate(double fps) {
		
		if (fps == 23.98f)
		{
			return "24000/1001";
		}
		else if (fps == 29.97f)
		{
			return "30000/1001";
		}
		else if (fps == 59.94f)
		{
			return "60000/1001";
		}
		else
			return String.valueOf(fps);
	}

 	public static String setLogo() {
		
		if (Main.caseAddWatermark.isSelected() && Main.overlayDeviceIsRunning)
		{
			return " " + RecordInputDevice.setOverlayDevice(); 
		}
		else if (Main.caseAddWatermark.isSelected())
		{
			return " -i " + '"' + Main.logoFile + '"'; 
		}
		
		return "";
	}
	
	public static String setWatermark(String filterComplex) {
		
		if (Main.caseAddWatermark.isSelected())
	    {			
			//IMPORTANT RESET SCALING
			FFprobe.analyzedMedia = null;
			
			if (VideoPlayerCore.videoPath == null || lblCurrentEncoding.getText().equals(new File(VideoPlayerCore.videoPath).getName()) == false) //Do not process scaling if it's the first item
			{		
				//IMPORTANT RESET SCALING
				VideoPlayerCore.videoPath = null;
								
				float scale = 0.0f;
				if (FFprobe.previousImageWidth > 0)	
				{
					scale = ((float) FFprobe.imageWidth / FFprobe.previousImageWidth);
					
					if (scale != 0.0f)
					{			
						Main.textWatermarkSize.setText(String.valueOf(Math.round(Integer.parseInt(Main.textWatermarkSize.getText()) * scale)));
					}
				}
				
				VideoPlayerUI.resizeAll();
				
				VideoPlayerOverlay.loadWatermark(Integer.parseInt(Main.textWatermarkSize.getText()));
				if (Main.watermarkPreset != null)
				{
					Main.logo.setLocation((int) Math.floor(Integer.valueOf(Main.textWatermarkPosX.getText()) / Main.playerRatio), (int) Math.floor(Integer.valueOf(Main.textWatermarkPosY.getText()) / Main.playerRatio));
				}
			}
			
			float imageRatio = 1.0f;
			
			int ow = FFprobe.imageWidth;  
			
			if (comboFonctions.getSelectedItem().toString().equals("DVD") == false && comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
			{
				if (comboResolution.getSelectedItem().toString().contains("%"))
				{
					double value = (double) Integer.parseInt(comboResolution.getSelectedItem().toString().replace("%", "")) / 100;
					
					ow = (int) Math.round(ow * value);
				}					
				else if (comboResolution.getSelectedItem().toString().contains("x"))
				{
					if (comboResolution.getSelectedItem().toString().contains("AI"))
					{
						if (Main.comboResolution.getSelectedItem().toString().contains("2x"))
						{
							ow = (int) Math.round(ow * 2);
						}
						else
						{
							ow = (int) Math.round(ow * 4);
						}
					}
					else
					{
						String s[] = comboResolution.getSelectedItem().toString().split("x");					
			        	ow = Integer.parseInt(s[0]); 
					}
				}
				else if (comboResolution.getSelectedItem().toString().contains(":"))
				{
					String s[] = comboResolution.getSelectedItem().toString().split(":");
					
					if (s[0].equals("auto"))
					{
						ow = Math.round(FFprobe.imageHeight / Integer.parseInt(s[1]));
					}
					else if (s[1].equals("auto"))
					{
						ow = Math.round(FFprobe.imageWidth / Integer.parseInt(s[0]));
					}
					else //ratio like 4:1 etc...
					{
						ow = Integer.parseInt(s[1]);
					}
				}

	        	if (VideoEncoders.setScalingFirst())
				{
	        		imageRatio = (float) FFprobe.imageWidth / ow;
				}
			}

			int xOffset = 0;
			int yOffset = 0;
			
			if (Main.caseEnableCrop.isSelected())
			{
				xOffset = Integer.parseInt(Main.textCropPosX.getText());
				yOffset = Integer.parseInt(Main.textCropPosY.getText());
			}
			
			float size = (float) Integer.parseInt(Main.textWatermarkSize.getText()) / 100;			

        	if (filterComplex != "") 	
        	{
            	filterComplex = "[0:v]" + filterComplex + "[v];[1:v]scale=iw*" + ((double) 1 / imageRatio) * size + ":ih*" + ((double) 1 / imageRatio) * size +			
        				",lut=a=val*" + ((float) Integer.parseInt(Main.textWatermarkOpacity.getText()) / 100) + 
        				"[scaledwatermark];[v][scaledwatermark]overlay=" + Math.round((Integer.parseInt(Main.textWatermarkPosX.getText()) - xOffset) / imageRatio) + ":" + Math.round((Integer.parseInt(Main.textWatermarkPosY.getText()) - yOffset) / imageRatio);
        	}
        	else
        	{	
            	filterComplex = "[1:v]scale=iw*" + ((double) 1 / imageRatio) * size + ":ih*" + ((double) 1 / imageRatio) * size +
        				",lut=a=val*" + ((float) Integer.parseInt(Main.textWatermarkOpacity.getText()) / 100) + 
        				"[scaledwatermark];[0:v][scaledwatermark]overlay=" + Math.round((Integer.parseInt(Main.textWatermarkPosX.getText()) - xOffset) / imageRatio) + ":" + Math.round((Integer.parseInt(Main.textWatermarkPosY.getText()) - yOffset) / imageRatio);
        	}

        }
        
		return filterComplex;
	}
	
	public static String setOverlay(String filterComplex, boolean limitToFHD) {
		
		if (Main.caseAddSubtitles.isSelected() && Main.subtitlesBurn)
    	{    		
        	String i[] = FFprobe.imageResolution.split("x");

        	int ImageWidth = Integer.parseInt(i[0]);
        	
        	int posX = (Math.round(ImageWidth - Integer.parseInt(Main.textSubsWidth.getText())) / 2);

        	if (Main.caseEnableCrop.isSelected())
        	{
        		posX -= Integer.parseInt(Main.textCropPosX.getText());
        	}
        	
        	if (limitToFHD)
        	{
        		String s[] = "1920x1080".split("x");
            	if (comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
            		s = comboResolution.getSelectedItem().toString().split("x");
            	
            	int iw = Integer.parseInt(i[0]);
            	int ow = Integer.parseInt(s[0]);  
            	
            	float imageRatio = (float) iw/ow;
            	
            	posX =  Math.round(posX / imageRatio);
        	}
        	else if (comboFonctions.getSelectedItem().toString().equals("DVD") == false && comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
        	{
        		String s[] = FFprobe.imageResolution.split("x"); 
				
        		if (comboResolution.getSelectedItem().toString().contains("%"))
				{
					double value = (double) Integer.parseInt(comboResolution.getSelectedItem().toString().replace("%", "")) / 100;
					
					s[0] = String.valueOf(Math.round(Integer.parseInt(s[0]) * value));
					s[1] = String.valueOf(Math.round(Integer.parseInt(s[1]) * value));
				}
        		
				else					
					s = comboResolution.getSelectedItem().toString().split("x");
	        	
        		int iw = Integer.parseInt(i[0]);
	        	int ow = 0;
	        	
	        	if (comboResolution.getSelectedItem().toString().contains(":"))
				{
					s = comboResolution.getSelectedItem().toString().split(":");
					
					if (s[0].equals("auto"))
					{
						ow = Math.round(FFprobe.imageHeight / Integer.parseInt(s[1]));
					}
					else if (s[1].equals("auto"))
					{
						ow = Math.round(FFprobe.imageWidth / Integer.parseInt(s[0]));
					}
					else //ratio like 1:4 etc...
					{
						ow = Integer.parseInt(s[1]);
					}
				}
	        	else
	        	{
		        	ow = Integer.parseInt(s[0]);
	        	}
        		
	        	float imageRatio = (float) iw/ow;
	        		        		        	
	        	posX = Math.round(posX / imageRatio);
        	}
    		
    		if (Main.caseAddWatermark.isSelected())
			{
    			filterComplex += "[p];[p][2:v]overlay=shortest=1:x=" + posX;
			}
    		else
    		{
        		if (filterComplex != "")
        			filterComplex += "[p];[p][1:v]overlay=shortest=1:x=" + posX;
        		else
        			filterComplex = "[0:v][1:v]overlay=shortest=1:x=" + posX;
    		}
      	}
    	
    	return filterComplex;
	}	
	
	private static synchronized String findFont(String fontName) {
	    if (fontName == null || fontName.isBlank())
	        return "";	    
	    
	    if (fullNames == null)
	    {             // scan only once
	        fullNames = new HashMap<>();
	        for (String folder : getFontFolders()) {
	            scan(new File(folder));
	        }
	    }
	    
	    String wanted = normalize(fontName);
	    String path = fullNames.get(wanted);
	    if (path == null)
	        path = families.get(wanted);
	        
	    return path == null ? "" : path;
	}
	
	private static List<String> getFontFolders() {

	    String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
	    String home = System.getProperty("user.home");

	    List<String> folders = new ArrayList<>();

	    if (os.contains("mac")) {
	        folders.add("/Library/Fonts");
	        folders.add("/System/Library/Fonts");
	        folders.add(home + "/Library/Fonts");
	    }
	    else if (os.contains("win")) {
	        // System fonts
	        String winDir = System.getenv("WINDIR");
	        folders.add((winDir != null ? winDir : "C:\\Windows") + "\\Fonts");

	        // User fonts (Windows 10/11)
	        String localAppData = System.getenv("LOCALAPPDATA");
	        if (localAppData != null) {
	            folders.add(localAppData + "\\Microsoft\\Windows\\Fonts");
	        }
	    }
	    else { // Linux
	        folders.add("/usr/share/fonts");
	        folders.add("/usr/local/share/fonts");
	        folders.add(home + "/.fonts");
	        folders.add(home + "/.local/share/fonts");
	    }

	    return folders;
	}

	private static String normalize(String name) {
	    return name.toLowerCase(Locale.ROOT).replaceAll("[\\s_-]", "");
	}

	private static void scan(File folder) {
	    File[] files = folder.listFiles();
	    if (files == null) {
	        return;
	    }
	    for (File file : files) {
	        if (file.isDirectory()) {        // Linux and macOS use subfolders
	            scan(file);
	            continue;
	        }
	        if (!file.getName().toLowerCase(Locale.ROOT).matches(".*\\.(ttf|otf|ttc)")) {
	            continue;
	        }
	        try {
	            // createFonts also handles .ttc collections
	            for (Font font : Font.createFonts(file)) {
	                String full = font.getFontName(Locale.ENGLISH);
	                String path = file.getAbsolutePath();

	                fullNames.putIfAbsent(normalize(full), path);
	                fullNames.putIfAbsent(normalize(font.getPSName()), path);

	                // For a family name, prefer the shortest full name
	                // (usually the regular face)
	                String family = normalize(font.getFamily(Locale.ENGLISH));
	                int rank = normalize(full).replace("regular", "").length();
	                if (rank < familyRank.getOrDefault(family, Integer.MAX_VALUE)) {
	                    familyRank.put(family, rank);
	                    families.put(family, path);
	                }
	            }
	        } catch (Exception e) {}
	    }
	}
}
