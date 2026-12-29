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
import shutterencoder.functions.settings.Timecode;
import shutterencoder.functions.utils.FunctionUtils;
import shutterencoder.library.Demucs;
import shutterencoder.library.FFmpeg;
import shutterencoder.library.FFprobe;
import shutterencoder.ui.main.Main;
import shutterencoder.ui.main.UIController;
import shutterencoder.ui.videoplayer.VideoPlayerCore;
import shutterencoder.ui.videoplayer.VideoPlayerUI;
import shutterencoder.ui.videoplayer.VideoPlayerUtils;

public class AudioSeparation extends Main {

	public static Thread thread;
	public static File separationFolder;
	
	public static void main() {
				
		thread = new Thread(new Runnable() {	
			
			@Override
			public void run() {
				
				if (scanIsRunning == false)
					FunctionUtils.completed = 0;
				
				lblFilesEnded.setText(FunctionUtils.completedFiles(FunctionUtils.completed));

				for (int i = 0 ; i < list.getSize() ; i++)
				{		
					File file = FunctionUtils.setInputFile(new File(list.getElementAt(i)));	
														
					if (file == null)
						break;
					
					try {
						
						String fileName = file.getName();
						String extension =  fileName.substring(fileName.lastIndexOf("."));
						
						lblCurrentEncoding.setText(fileName);	
						
						//Data analyze
						if (FunctionUtils.analyze(file, false, false) == false)
							continue;	
						
						//Write the in and out values before getInputAndOutput()
						if (VideoPlayerUI.caseApplyCutToAll.isSelected())
						{							
							VideoPlayerCore.videoPath = file.toString();							
							VideoPlayerUtils.updateGrpIn(Timecode.getNTSCtimecode(InputAndOutput.savedInPoint));
							VideoPlayerUtils.updateGrpOut(Timecode.getNTSCtimecode(((double) FFprobe.totalLength / 1000 * FFprobe.accurateFPS) - InputAndOutput.savedOutPoint));							
							VideoPlayerUtils.setFileList();	
						}
						
						//InOut	
						InputAndOutput.getInputAndOutput(VideoPlayerUtils.getFileList(file.toString(), FFprobe.totalLength));
								
						//Output folder
						String labelOutput = FunctionUtils.setOutputDestination("", file);
						
						//Stem names: the prefix and suffix of the output panel, {title} being the file name
						String title = fileName.substring(0, fileName.lastIndexOf("."));
						
						String prefix = "";
						if (casePrefix.isSelected())
						{
							prefix = FunctionUtils.setPrefixSuffix(txtPrefix.getText(), false).replace("{title}", title);
						}
						
						String suffix = "";
						if (btnExtension.isSelected())
						{
							suffix = FunctionUtils.setPrefixSuffix(txtExtension.getText(), false).replace("{title}", title);
						}
						
						//Separate the prefix and the suffix from the stem name (vocals, drums...) with an underscore, as the other names
						if (prefix.isEmpty() == false && "_- .".indexOf(prefix.charAt(prefix.length() - 1)) == -1)
							prefix += "_";
						
						if (suffix.isEmpty() == false && "_- .".indexOf(suffix.charAt(0)) == -1)
							suffix = "_" + suffix;
						
						//Working folder
						separationFolder = new File(labelOutput + "/" + fileName.replace(extension, ""));
						
						if (separationFolder.exists())
						{
							for (File f : separationFolder.listFiles()) 
							{
								f.delete();
							}
						}
						else
							separationFolder.mkdir();

						//Wave output
						File waveFile = new File(separationFolder.toString() + "/" + fileName.replace(extension, ".wav"));
						
						//Command
						String cmd = " -c:a pcm_s16le -ar 44.1k -vn -y ";
						
						//audio bit depth
						if (FFprobe.audioCodec.contains("pcm_s24"))
						{
							cmd = " -c:a pcm_s24le -ar 44.1k -vn -y ";
						}
						else if (FFprobe.audioCodec.contains("pcm_f32"))
						{
							cmd = " -c:a pcm_f32le -ar 44.1k -vn -y ";
						}
										
						FFmpeg.run(InputAndOutput.setInputString(InputAndOutput.inPoint, " -i " + '"' + file.toString() + '"', InputAndOutput.outPoint) + cmd + '"' + waveFile.toString() + '"');		
						
						try {
							FFmpeg.runProcess.join();
						} catch (InterruptedException e) {
						    Thread.currentThread().interrupt();
						}
						
						String model = "htdemucs_6s";						
						if (cancelled == false)
						{
							lblCurrentEncoding.setText(fileName);
							lblElapsedTime.setVisible(false);
														
							//Run demucs
							Demucs.run(model, separationFolder.toString(), waveFile.toString(), comboFilter.getSelectedItem().toString(), prefix, suffix);
										
							try {
								Demucs.runProcess.join();
							} catch (InterruptedException e) {
							    Thread.currentThread().interrupt();
							}							
							
							waveFile.delete();
							
							//No stem written (demucs failed): report it instead of leaving an empty folder
							//(demucs always creates an empty model folder, so only files count)
							File[] stems = separationFolder.listFiles(File::isFile);
							if (Demucs.error || stems == null || stems.length == 0)
								FFmpeg.error = true;
						}
						
						//The model folder is empty, because of the filename pattern
						File modelFolder = new File(separationFolder.toString() + "/" + model);		
						if (modelFolder.exists())
							modelFolder.delete();
						
						if (cancelled || FFmpeg.error)
						{
							separationFolder.delete();
						}
														
						if (FFmpeg.saveCode == false)
						{
							lastActions(separationFolder, labelOutput);
						}						
					}
					catch (Exception e)
					{
						FFmpeg.error  = true;
						e.printStackTrace();
					}
				}

				UIController.endOfFunction();				
			}
			
		});
		thread.start();
    }
	
	private static void lastActions(File fileOut, String output) {
		
		FunctionUtils.cleanFunction(null, fileOut.toString(), fileOut, output);

		VideoPlayerCore.videoPath = null;
		VideoPlayerCore.playerRepaint();
		
		//Sending processes
		FunctionUtils.addFileForMail(fileOut.toString());
	}
	
}
