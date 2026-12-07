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

package shutterencoder.functions;

import java.io.File;

import shutterencoder.functions.settings.InputAndOutput;
import shutterencoder.functions.utils.FunctionUtils;
import shutterencoder.library.Exiftool;
import shutterencoder.library.FFmpeg;
import shutterencoder.library.FFprobe;
import shutterencoder.ui.main.Main;
import shutterencoder.ui.main.UIController;
import shutterencoder.ui.others.Ftp;
import shutterencoder.ui.others.RenderQueue;
import shutterencoder.ui.videoplayer.VideoPlayerCore;
import shutterencoder.ui.videoplayer.VideoPlayerUtils;

public class Command extends Main {
	
	public static void main() {
		
		Thread thread = new Thread(new Runnable(){			
			@Override
			public void run() {
				
				if (scanIsRunning == false)
					FunctionUtils.completed = 0;
				
				lblFilesEnded.setText(FunctionUtils.completedFiles(FunctionUtils.completed));

				for (int i = 0 ; i < list.getSize() ; i++)
				{
					//Render queue only accept selected files
					if (btnStart.getText().equals(Main.language.getProperty("btnAddToRender")))
					{
						boolean isSelected = false;
						
						for (String input : Main.fileList.getSelectedValuesList())
						{
							if (list.getElementAt(i).equals(input))
							{
								isSelected = true;
							}
						}	
						
						if (isSelected == false)
						{
							continue;
						}							
					}
					
					File file = FunctionUtils.setInputFile(new File(list.getElementAt(i)));		
					
					if (file == null)
						break;
		            
					try {
						
						String fileName = file.getName();
						final String extension =  fileName.substring(fileName.lastIndexOf("."));
						
						lblCurrentEncoding.setText(fileName);
						
						//Output folder
						String labelOutput = FunctionUtils.setOutputDestination("", file);

						//File output name
						String prefix = "";	
						if (casePrefix.isSelected())
						{
							prefix = FunctionUtils.setPrefixSuffix(txtPrefix.getText(), false);
						}
						
						String extensionName = "";	
						if (btnExtension.isSelected())
						{
							extensionName = FunctionUtils.setPrefixSuffix(txtExtension.getText(), false);
						}	
						
						//Output name
						String fileOutputName =  labelOutput + "/" + prefix + fileName.replace(extension, extensionName + comboFilter.getEditor().getItem().toString()) ; 		

						//File output
						File fileOut = new File(fileOutputName);					
						if(fileOut.exists())
						{						
							fileOut = FunctionUtils.fileReplacement(labelOutput, prefix + fileName, extension, "_", comboFilter.getEditor().getItem().toString());
							
							if (fileOut == null)
							{
								cancelled = true;
								break;
							}	
							else if (fileOut.toString().equals("skip"))
							{
								continue;
							}
						}
						
						//Command
						String cmd;
						if (comboFonctions.getEditor().getItem().toString().contains("-passlogfile")) //Passlogfile
						{
							String[] passlogfile = comboFonctions.getEditor().getItem().toString().substring(comboFonctions.getEditor().getItem().toString().indexOf("-passlogfile") + 13).split("\"");				
							cmd = comboFonctions.getEditor().getItem().toString().replace("ffmpeg", "").replace("-passlogfile " + '"' + passlogfile[1] + '"', "-passlogfile " + '"' + fileOut + '"') + " -y " ;
						}
						else
							cmd = comboFonctions.getEditor().getItem().toString().replace("exiftool", "").replace("ffmpeg", "");
						
						if (comboFonctions.getEditor().getItem().toString().contains("ffmpeg"))
						{
							cmd += " -y ";
							
							//InOut	
							InputAndOutput.getInputAndOutput(VideoPlayerUtils.getFileList(file.toString(), FFprobe.totalLength));
							
							FFmpeg.run(InputAndOutput.setInputString(InputAndOutput.inPoint, " -i " + '"' + file.toString() + '"', InputAndOutput.outPoint) + cmd + '"'  + fileOut + '"');		
							
							try {
								FFmpeg.runProcess.join();
							} catch (InterruptedException e) {
							    Thread.currentThread().interrupt();
							}
							
					        if (cmd.contains("-pass"))
		         			{
					        	FFmpeg.run(InputAndOutput.setInputString(InputAndOutput.inPoint, " -i " + '"' + file.toString() + '"', InputAndOutput.outPoint) + cmd.replace("-pass 1", "-pass 2") + '"'  + fileOut + '"');		
		         			}
		
					        try {
								FFmpeg.runProcess.join();
							} catch (InterruptedException e) {
							    Thread.currentThread().interrupt();
							}
						}
						else if (comboFonctions.getEditor().getItem().toString().contains("exiftool"))
						{
							btnStart.setEnabled(false);
							
							Exiftool.run(" -tagsfromfile " + '"'  + file.toString() + '"' + " " + cmd  + " " + '"'  + file.toString() + '"');		
							
							do
							{
								Thread.sleep(100);
							} while (Exiftool.isRunning);
							
							btnStart.setEnabled(true);
						}
												
				        //Removing temporary files
						final File folder = new File(fileOut.getParent());
						FunctionUtils.listFilesForFolder(fileName.replace(extension, ""), folder);
	
						if (FFmpeg.saveCode == false && btnStart.getText().equals(Main.language.getProperty("btnAddToRender")) == false)
						{
							if (lastActions(file, fileName, fileOut, labelOutput))
							break;
						}
					
					} catch (InterruptedException e) {
						FFmpeg.error  = true;
					}
				}	

				if (btnStart.getText().equals(Main.language.getProperty("btnAddToRender")))
				{
					//Reset data for the current selected file
					VideoPlayerCore.videoPath = null;
					VideoPlayerUtils.setMedia();
					
					try {
						VideoPlayerCore.loadMedia.join();
					} catch (InterruptedException e) {
					    Thread.currentThread().interrupt();
					}
					
					RenderQueue.completeQueueBuild();
				}
				else
				{
					UIController.endOfFunction();					
				}
			}
			
		});
		thread.start();
		
    }
		
	private static boolean lastActions(File file, String fileName, File fileOut, String output) {
		
		if (FunctionUtils.cleanFunction(file, fileName, fileOut, output))
			return true;
		
		//Sending processes
		FunctionUtils.addFileForMail(fileName);	
		Ftp.sendToFtp(fileOut);
		FunctionUtils.copyFile(fileOut);
		
		
		//Watch folder
		if (Main.scanIsRunning)
		{
			FunctionUtils.moveScannedFiles(file);
			Command.main();
			return true;
		}
		return false;
	}

}
