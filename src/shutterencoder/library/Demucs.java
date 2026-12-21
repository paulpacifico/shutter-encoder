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

package shutterencoder.library;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

import javax.swing.JOptionPane;

import shutterencoder.ui.main.Main;
import shutterencoder.ui.main.UIController;
import shutterencoder.ui.others.Console;
import shutterencoder.utils.Utils;

public class Demucs extends Main {
	
	public static Thread runProcess;
	public static Process process;
	private static File demucsFolder = new File(documents.toString() + "/Library/demucs");
	private static File demucs;
	public static boolean error = false;
	public static boolean isRunning = false;

	//Launcher used instead of "python -m demucs". Since torchaudio 2.9, saving audio goes through torchcodec,
	//which only loads FFmpeg shared libraries up to version 8. When they can't be loaded, demucs finishes without
	//writing any stem, so the saving falls back to the FFmpeg binary shipped with Shutter Encoder.
	private static final String[] LAUNCHER = {
		"# Shutter Encoder launcher for demucs.",
		"# torchaudio >= 2.9 saves audio through torchcodec, which needs FFmpeg shared",
		"# libraries of a supported version (4 to 8). When they can't be loaded the stems",
		"# are never written. In that case fall back to the FFmpeg binary Shutter Encoder",
		"# already ships (path in SHUTTER_FFMPEG).",
		"import os",
		"import subprocess",
		"import sys",
		"",
		"if os.name == \"nt\" and os.environ.get(\"SHUTTER_DLL_DIR\"):",
		"    os.add_dll_directory(os.environ[\"SHUTTER_DLL_DIR\"])",
		"",
		"import torchaudio",
		"",
		"_original_save = torchaudio.save",
		"",
		"",
		"def _save_with_ffmpeg(path, src, sample_rate, encoding=None, bits_per_sample=None, **kwargs):",
		"    ffmpeg = os.environ.get(\"SHUTTER_FFMPEG\")",
		"    if not ffmpeg:",
		"        raise RuntimeError(\"SHUTTER_FFMPEG is not set\")",
		"",
		"    path = str(path)",
		"    data = src.detach().cpu().float().numpy()",
		"    if data.ndim == 1:",
		"        data = data.reshape(1, -1)",
		"    channels = data.shape[0]",
		"",
		"    if path.lower().endswith(\".flac\"):",
		"        codec = [\"-c:a\", \"flac\", \"-sample_fmt\", \"s32\" if bits_per_sample == 24 else \"s16\"]",
		"        if bits_per_sample == 24:",
		"            codec += [\"-bits_per_raw_sample\", \"24\"]",
		"    elif encoding == \"PCM_F\":",
		"        codec = [\"-c:a\", \"pcm_f32le\"]",
		"    else:",
		"        codec = [\"-c:a\", {16: \"pcm_s16le\", 24: \"pcm_s24le\", 32: \"pcm_s32le\"}.get(bits_per_sample or 16, \"pcm_s16le\")]",
		"",
		"    cmd = [ffmpeg, \"-hide_banner\", \"-loglevel\", \"error\", \"-y\",",
		"           \"-f\", \"f32le\", \"-ar\", str(sample_rate), \"-ac\", str(channels), \"-i\", \"pipe:0\"] + codec + [path]",
		"    result = subprocess.run(cmd, input=data.T.astype(\"<f4\").tobytes(), stdout=subprocess.PIPE, stderr=subprocess.PIPE)",
		"    if result.returncode != 0:",
		"        raise RuntimeError(\"ffmpeg could not write \" + path + \": \" + result.stderr.decode(errors=\"replace\"))",
		"",
		"",
		"def _save(path, src, sample_rate, *args, **kwargs):",
		"    try:",
		"        return _original_save(path, src, sample_rate, *args, **kwargs)",
		"    except Exception as error:",
		"        print(\"torchaudio could not save (\" + str(error).splitlines()[0] + \"), using ffmpeg instead\", flush=True)",
		"        return _save_with_ffmpeg(path, src, sample_rate, *args, **kwargs)",
		"",
		"",
		"torchaudio.save = _save",
		"",
		"from demucs.separate import main",
		"",
		"if __name__ == \"__main__\":",
		"    sys.argv[0] = \"demucs\"",
		"    main()"
	};

	private static File writeLauncher() throws IOException {
		
		File launcher = new File(demucsFolder, "shutter_demucs.py");
		Files.write(launcher.toPath(), String.join("\n", LAUNCHER).getBytes(StandardCharsets.UTF_8));
		
		return launcher;
	}

	public static void checkDemucs() {

		if (System.getProperty("os.name").contains("Windows"))
		{
			demucs = new File(demucsFolder + "/demucs/demucs.py");
		}
		else
			demucs = new File(demucsFolder + "/bin/demucs");
		
		//Download ffmpeg for Linux because it need shared libs
		if (System.getProperty("os.name").contains("Linux"))
		{
			Python.checkFFmpegForLinux();			
		}
							
		if (demucs.exists() == false)
		{		
			int q =  JOptionPane.showConfirmDialog(Main.frame, Main.language.getProperty("additionalFiles") + System.lineSeparator() + Main.language.getProperty("wantToDownload"), Main.language.getProperty("functionSeparation"), JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);	    						 
			if (q == JOptionPane.YES_OPTION)
			{	    									
				if (System.getProperty("os.name").contains("Windows"))
				{
					String[] cmd = { demucsFolder.toString() + "/python.exe", "-m", "pip", "install", "demucs", "torch==2.9.1", "torchaudio==2.9.1", "torchcodec==0.9.1", "numpy==1.25.2", "--target", demucsFolder.toString(), "--no-warn-script-location" };
					Python.installModule(demucsFolder, cmd, demucs);						 	
				}
				else
				{
					String[] cmd = { demucsFolder.toString() + "/bin/python3", "-m", "pip", "install", "demucs", "torch==2.9.1", "torchaudio==2.9.1", "torchcodec==0.9.1", "numpy==1.25.2", "--no-warn-script-location" };
					Python.installModule(demucsFolder, cmd, demucs);			
				}
			}
			else
				comboFonctions.setSelectedItem("");			
		}
	}
		
	private static String escape(String text) {
		
		return text.replace("{", "{{").replace("}", "}}").replace("/", "-").replace("\\", "-");
	}
		
	public static void run(String model, String output, String file, String selection, String prefix, String suffix) {
		
		UIController.disableAll();
		error = false;
		progressBar.setValue(0);		
		btnStart.setEnabled(false);
		
		runProcess = new Thread(new Runnable() {	
			
			@Override
			public void run() {
					
				try {		
										
					ProcessBuilder processBuilder = new ProcessBuilder();
					
					File launcher = writeLauncher();
					
					if (System.getProperty("os.name").contains("Windows"))
					{
						processBuilder.command().add(demucsFolder.toString() + "/python.exe");
						processBuilder.environment().put("SHUTTER_DLL_DIR", Utils.getLibraryPath().replace("/", "\\"));
					}
					else
						processBuilder.command().add(demucsFolder.toString() + "/bin/python3");
					
					processBuilder.command().add(launcher.toString());
					processBuilder.environment().put("SHUTTER_FFMPEG", System.getProperty("os.name").contains("Windows") ? FFmpeg.PathToFFMPEG : FFmpeg.PathToFFMPEG.replace("\\", ""));
					
					processBuilder.command().add("-n");
					processBuilder.command().add(model);
					
					//Separate all tracks
					if (comboFilter.getSelectedIndex() != 0)
						processBuilder.command().add("--two-stems=" + selection);
					
					//Audio bit depth
					if (FFprobe.audioCodec.contains("pcm_s24") || FFprobe.audioCodec.contains("pcm_f32"))
					{
						processBuilder.command().add("--int24");
						processBuilder.command().add("--flac");
					}
					
					processBuilder.command().add("-o");
					processBuilder.command().add(output);
					processBuilder.command().add("--filename");
					//Prefix and suffix are literal text for demucs, which reads braces as its own placeholders
					processBuilder.command().add("../" + escape(prefix) + "{stem}" + escape(suffix) + ".{ext}");
					processBuilder.command().add(file);
				
					Console.consolePYTHON.append(language.getProperty("command") + " " + String.join(" ", processBuilder.command()));	
					
					//Adding ffmpeg the the PATH environment						        			        
			        if (System.getProperty("os.name").contains("Mac"))
			        {
			        	Map<String, String> env = processBuilder.environment();			        	
			        	env.put("PATH", new File(FFmpeg.PathToFFMPEG).getParent().replace("\\", "") + ":" + System.getenv("PATH"));
			        	env.put("DYLD_LIBRARY_PATH", new File(FFmpeg.PathToFFMPEG).getParent().replace("\\", ""));
			        }
			        
			        processBuilder.environment().put("PYTHONUNBUFFERED", "1");
			        processBuilder.environment().put("TERM", "xterm"); // Tricks tqdm into thinking it's a real terminal
					processBuilder.redirectErrorStream(true);

					isRunning = true;	
					process = processBuilder.start();
		            
		            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
		            
		            Console.consolePYTHON.append(System.lineSeparator());
			        
					progressBar.setMaximum(100);
							            		            
		            String line;		
		            boolean downloadModel = false;
		            while ((line = reader.readLine()) != null)
		            {
		            	if (line.contains("Downloading"))
		            		downloadModel = true;
		            	
		            	if (downloadModel)
		            	{
		            		if (line.contains("Selected model"))
		            		{
		            			downloadModel = false;
		            		}
		            		else
		            			lblCurrentEncoding.setText(language.getProperty("downloadingAIModel"));
		            	}
		            	else
		            		lblCurrentEncoding.setText(new File(file).getName());
		            	
		            	if (line.contains("%"))
		            	{
		            		String s[] = line.split("%");
		            		progressBar.setValue(Integer.valueOf(s[0].replace(" ","")));
		            	} 
		            	
		            	if (line.contains("RuntimeError") || line.contains("Error:"))
		            	{
		            		error = true;
		            		FFmpeg.errorLog.append(line + System.lineSeparator());
		            	}
		            	
		            	if (cancelled)
		            		break;
		            	
		                Console.consolePYTHON.append(line + System.lineSeparator());
		            }
		            
		            if (process.waitFor() != 0)
		            	error = true;
		            
		            Console.consolePYTHON.append(System.lineSeparator());
					
					isRunning = false;	    
		            
				} catch (Exception e) {
					error = true;
					e.printStackTrace();
				}
				finally {
					UIController.enableAll();
				}
			}
			
		});
		runProcess.start();
	}
}