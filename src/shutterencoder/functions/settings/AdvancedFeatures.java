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

import shutterencoder.functions.utils.FunctionUtils;
import shutterencoder.functions.utils.Libplacebo;
import shutterencoder.library.FFprobe;
import shutterencoder.library.LibraryUtils;
import shutterencoder.ui.main.Main;
import shutterencoder.ui.others.Settings;

public class AdvancedFeatures extends Main {
		
	public static String setDeinterlace(boolean progressiveOutput, boolean noGPU, String filterComplex) {		
		
		if (caseForcerDesentrelacement.isSelected() && comboForcerDesentrelacement.getSelectedItem().toString().equals("detelecine"))	
		{
			String detelecineFields = "top";
			if (lblTFF.getText().equals("BFF"))
				detelecineFields = "bottom";
			
			if (filterComplex != "") filterComplex += ",";
			
			filterComplex += comboForcerDesentrelacement.getSelectedItem().toString() + "=first_field=" + detelecineFields;
		}
		else if (FFprobe.interlaced != null && FFprobe.interlaced.equals("1") && caseForcerEntrelacement.isSelected() == false && progressiveOutput				
		|| FFprobe.interlaced != null && FFprobe.interlaced.equals("1") && caseConform.isSelected() && (comboConform.getSelectedItem().toString().equals(language.getProperty("conformBySlowMotion")) || comboConform.getSelectedItem().toString().equals(language.getProperty("conformByInterpolation")))
		|| caseForcerDesentrelacement.isSelected())
		{
			int doubler = 0;
			String field = FFprobe.fieldOrder;
			if (lblTFF.getText().contains("x2") && caseForcerDesentrelacement.isSelected())
			{
				doubler = 1;
				
				if (lblTFF.getText().equals("x2 T"))
				{
					field = "0";
				}
				else if (lblTFF.getText().equals("x2 B"))
				{
					field = "1";
				}
			}
			
			//Format
			String bitDepth = FFprobe.imageDepth == 10 ? "p010" : "nv12";
						
			if (LibraryUtils.isGPUCompatible && comboGPUFilter.getSelectedItem().toString().equals(language.getProperty("aucun")) == false && noGPU == false)
			{
				//GPU filter
				if ((LibraryUtils.autoCUDA || (LibraryUtils.cudaAvailable && Main.comboGPUFilter.getSelectedItem().toString().equals("cuda")))
				&& (caseForcerDesentrelacement.isSelected() == false || comboForcerDesentrelacement.getSelectedItem().toString().equals("bwdif") || comboForcerDesentrelacement.getSelectedItem().toString().equals("yadif")))
				{				
					if (filterComplex != "") filterComplex += ",";
					
					if (caseForcerDesentrelacement.isSelected() == false) // => Auto deinterlacing
					{
						filterComplex += "bwdif_cuda=" + doubler + ":" + field + ":0,hwdownload,format=" + bitDepth;
					}
					else
						filterComplex += comboForcerDesentrelacement.getSelectedItem().toString().replace("bwdif", "bwdif_cuda").replace("yadif", "yadif_cuda") + "=" + doubler + ":" + field + ":0,hwdownload,format=" + bitDepth;
				}
				else if ((LibraryUtils.autoQSV || (LibraryUtils.qsvAvailable && Main.comboGPUFilter.getSelectedItem().toString().equals("qsv")))
				&& (caseForcerDesentrelacement.isSelected() == false || comboForcerDesentrelacement.getSelectedItem().toString().equals("bwdif") || comboForcerDesentrelacement.getSelectedItem().toString().equals("advanced")))
				{		
					if (filterComplex != "") filterComplex += ",";
					
					if (caseForcerDesentrelacement.isSelected() == false) // => Auto deinterlacing
					{
						filterComplex += "vpp_qsv=deinterlace=1,hwdownload,format=" + bitDepth;
					}
					else
						filterComplex += comboForcerDesentrelacement.getSelectedItem().toString().replace("bwdif", "vpp_qsv=deinterlace=1").replace("advanced", "vpp_qsv=deinterlace=2") + ",hwdownload,format=" + bitDepth;
				}
				else if ((LibraryUtils.autoVULKAN || (LibraryUtils.vulkanAvailable && Main.comboGPUFilter.getSelectedItem().toString().equals("vulkan")))
				&& (caseForcerDesentrelacement.isSelected() == false || comboForcerDesentrelacement.getSelectedItem().toString().equals("bwdif") || comboForcerDesentrelacement.getSelectedItem().toString().equals("yadif")))
				{
					if (caseForcerDesentrelacement.isSelected() == false) // => Auto deinterlacing
					{
						filterComplex = Libplacebo.setLibplaceboFilter("", "deinterlace=bwdif");
					}
					else
						filterComplex = Libplacebo.setLibplaceboFilter("", "deinterlace=" + comboForcerDesentrelacement.getSelectedItem().toString());
				}
				else  //Do not use libplacebo deinterlace if GPU can decode the input otherwise the process is slower
				{
					if (filterComplex != "") filterComplex += ",";
					
					filterComplex += comboForcerDesentrelacement.getSelectedItem().toString() + "=" + doubler + ":" + field + ":0";
				}
				
			}
			else if (Libplacebo.useLibplaceboFilters
			&& comboGPUFilter.getSelectedItem().toString().equals(language.getProperty("aucun")) == false && noGPU == false && doubler == 0
			&& (caseForcerDesentrelacement.isSelected() == false || comboForcerDesentrelacement.getSelectedItem().toString().equals("bwdif") || comboForcerDesentrelacement.getSelectedItem().toString().equals("yadif")))
			{
				if (caseForcerDesentrelacement.isSelected() == false) // => Auto deinterlacing
				{
					filterComplex = Libplacebo.setLibplaceboFilter("", "deinterlace=bwdif");
				}
				else
					filterComplex = Libplacebo.setLibplaceboFilter("", "deinterlace=" + comboForcerDesentrelacement.getSelectedItem().toString());
			}
			else
			{
				if (filterComplex != "") filterComplex += ",";
				
				filterComplex += comboForcerDesentrelacement.getSelectedItem().toString() + "=" + doubler + ":" + field + ":0";
			}
		}							
		
		return filterComplex;
	}
	
	public static String setPreset() {
		
		switch (comboFonctions.getSelectedItem().toString())
		{			
			case "H.264":
			case "H.265":
				
		        if (caseQMax.isSelected())
		        {
		        	if (comboAccel.getSelectedItem().equals("Nvidia NVENC"))
		        	{
		        		return " -preset p7";
		        	}
		        	else if (comboAccel.getSelectedItem().equals("AMD AMF Encoder"))
		        	{
		        		return " -preset quality";
		        	}
			        else
			        	return " -preset veryslow";
		        }
		        else if (caseForcePreset.isSelected())
		        {
		        	if (comboAccel.getSelectedItem().equals("Nvidia NVENC"))
		        	{
		        		return " -preset p" + (comboForcePreset.getSelectedIndex() + 1);
		        	}
					else
						return " -preset " + comboForcePreset.getSelectedItem().toString();
		        }
		        
		        break;
		        
			case "H.266":
				
				if (caseQMax.isSelected())
				{
			       return " -preset slower";
				}
				else if (caseForcePreset.isSelected())
				{
					return " -preset " + Main.comboForcePreset.getSelectedItem().toString();
				}
				else
				{
					 return " -preset faster";
				}
				
			case "AV1":
				
				 if (caseQMax.isSelected())
				 {
					 if (comboAccel.getSelectedItem().equals("Nvidia NVENC"))
		        	 {
			        	return " -preset p7";
	        		 }
					 else if (comboAccel.getSelectedItem().equals("AMD AMF Encoder"))
					 {
		        		return " -preset quality";
					 }
					 else
						return " -preset 0";
				 }
				 else if (caseForceSpeed.isSelected())
				 {
					 return " -preset " + Main.comboForceSpeed.getSelectedItem().toString();
				 }
				 
				 break;			
		        
			case "Blu-ray":
				
				if (caseQMax.isSelected())
				{
					return " -preset veryslow";
				}
				
				break;
		        
			case "MPEG-1":
			case "MPEG-2":
			case "WMV":
				
				if (caseQMax.isSelected())
				{
					return " -trellis 2 -cmp 2 -subcmp 2 -g 300";
				}
				
				break;
		
			case "Xvid":
				
				if (caseQMax.isSelected())
				{
					return " -mbd rd -flags +mv4+aic -trellis 2 -cmp 2 -subcmp 2 -g 300";
				}
				
				break;
				
			case "VP8":
			case "VP9":
				
				if (caseQMax.isSelected())
				{
					return " -speed 0 -quality best";
				}
		        else if (caseForceSpeed.isSelected())
		        {
					if (caseForceQuality.isSelected())
					{
						return " -speed " + Main.comboForceSpeed.getSelectedItem().toString() + " -quality " + Main.comboForceQuality.getSelectedItem().toString();
					}
					else
		        		return " -speed " + Main.comboForceSpeed.getSelectedItem().toString();
		        }
		        else
		        {
		        	if (caseForceQuality.isSelected())
					{
						return " -speed 4 -quality " + Main.comboForceQuality.getSelectedItem().toString();
					}
					else
						return " -speed 4";
		        }
		}
		
		return "";	
	}
		
	public static String setProfile() {
		
		switch (comboFonctions.getSelectedItem().toString())
		{
			case "AV1":
		
				if (caseForceLevel.isSelected())
		        	return " -profile:v " + Main.comboForceProfile.getSelectedItem().toString() + " -level " + Main.comboForceLevel.getSelectedItem().toString();
		    
				break;
					
			case "H.264":
				
				if (caseForceLevel.isSelected())
		        {
		        	String profile = Main.comboForceProfile.getSelectedItem().toString().replace("base", "baseline");
		            if (caseColorspace.isSelected() && profile.equals("high") && comboColorspace.getSelectedItem().toString().contains("10bits") && comboAccel.getSelectedItem().equals(language.getProperty("aucune").toLowerCase()))
		    			profile = "high10";
		            
		            return " -profile:v " + profile + " -level " + Main.comboForceLevel.getSelectedItem().toString();
		        }
		        else
		        {
		        	String profile = "high";
		            if (caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("10bits") && comboAccel.getSelectedItem().equals(language.getProperty("aucune").toLowerCase()))
		    			profile = "high10";
		            
		        	String s[] = FFprobe.imageResolution.split("x");
		        	if (comboResolution.getSelectedItem().toString().equals(language.getProperty("source")) == false)
		        	{
		        		if (comboResolution.getSelectedItem().toString().contains("%"))
						{
							double value = (double) Integer.parseInt(comboResolution.getSelectedItem().toString().replace("%", "")) / 100;
							
							s[0] = String.valueOf((int) (Integer.parseInt(s[0]) * value));
							s[1] = String.valueOf((int) (Integer.parseInt(s[1]) * value));
						}
		        		else if (comboResolution.getSelectedItem().toString().contains("AI"))
						{
							if (Main.comboResolution.getSelectedItem().toString().contains("2x"))
							{
								s[0] = String.valueOf(FFprobe.imageWidth * 2);
								s[1] = String.valueOf(FFprobe.imageHeight * 2);
							}
							else
							{
								s[0] = String.valueOf(FFprobe.imageWidth * 4);
								s[1] = String.valueOf(FFprobe.imageHeight * 4);
							}
						}
		        		else if (comboResolution.getSelectedItem().toString().contains("x"))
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
		        		else if (comboResolution.getSelectedItem().toString().contains(":"))
						{
		        			String i[] = FFprobe.imageResolution.split("x");
							s = comboResolution.getSelectedItem().toString().replace("auto", "1").split(":");
							
							int iw = Integer.parseInt(i[0]);
				        	int ih = Integer.parseInt(i[1]);          	
				        	int ow = Integer.parseInt(s[0]);
				        	int oh = Integer.parseInt(s[1]);        	
				        	float ir = (float) iw / ih;
									        	
							if (s[0].toString().equals("1")) // = auto
							{
								s[0] = String.valueOf((int) Math.round((float) oh * ir));
							}
			        		else
			        		{
			        			s[1] = String.valueOf((int) Math.round((float) ow / ir));
			        		}
						}
		        	}
		        			
		            int width = Integer.parseInt(s[0]);
		            int height = Integer.parseInt(s[1]); 
		
		            if (width > 1920 || height > 1080 || FFprobe.currentFPS >= 120.0f || FunctionUtils.setVideoBitrate() >= 100000)
		            	return " -profile:v " + profile; //level is auto selected by ffmpeg
		            else
		            	return " -profile:v " + profile + " -level 5.1";
		        }  
			
			case "H.265":
				
				if (caseForceLevel.isSelected())
		        {
		        	String profile = Main.comboForceProfile.getSelectedItem().toString();
		    		if (caseColorspace.isSelected() && profile.equals("main") && comboColorspace.getSelectedItem().toString().contains("10bits"))
		    		{
		    			profile = "main10";    
		    		}
		    		else if (caseColorspace.isSelected() && profile.equals("main") && comboColorspace.getSelectedItem().toString().contains("12bits"))
		    		{
		    			profile = "main12";    
		    		}
		    		else if (profile.equals("main422"))
		    		{
		    			if (caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("12bits"))
		    			{
		    				profile = "main422-12";    
		    			}
		    			else
		    				profile = "main422-10";    
		    		}
		    		else if (profile.equals("main444"))
		    		{
		    			if (caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("12bits"))
		    			{
		    				profile = "main444-12";  
		    			}
		    			else
		    				profile = "main444-10";    
		    		}
		    		
		    		if (comboAccel.getSelectedItem().equals("OSX VideoToolbox"))
		    		{
		    			profile = profile.replace("-", "");
		    		}
		        	
		    		return " -profile:v " + profile + " -level:v " + Main.comboForceLevel.getSelectedItem().toString();
		        }
		        else
		        {
		        	String profile = "main";
		        	if (caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("10bits"))
		        	{
		        		profile = "main10";
		        	}		        	
		        	else if (caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("12bits"))
		        	{
		        		profile = "main12";
		        	}
		        	
		        	return " -profile:v " + profile;
		        }
				
		}
		
		return "";
	}
	
	public static String setTune() {
		
		switch (comboFonctions.getSelectedItem().toString())
		{
			case "H.264":
			case "H.265":
				
				if (caseQMax.isSelected())
		        {
					if (comboAccel.getSelectedItem().equals("Nvidia NVENC"))
					{
						return " -tune hq" + getNvencQualityOptions();
					}
					else if (comboAccel.getSelectedItem().equals("AMD AMF Encoder"))
					{
						return " -quality quality" + getAmfQualityOptions();
					}
					else if (comboAccel.getSelectedItem().equals("Vulkan Video"))
			        {
						return " -tune hq";
			        }	
		        }
				else if (caseForceTune.isSelected())
		        {
		        	return " -tune " + Main.comboForceTune.getSelectedItem().toString();
		        }
		        
		        break;		
		  
			case "VP8":		  
			case "VP9":
				
				if (caseForceTune.isSelected())
				{
					return " -tune-content " + Main.comboForceTune.getSelectedItem().toString();
				}
				
				break;
				
			case "AV1":
				
				if (comboAccel.getSelectedItem().equals("Nvidia NVENC"))
		        {
					if (caseQMax.isSelected())
					{
						return " -tune 5" + getNvencQualityOptions();
					}
					else if (comboAccel.getSelectedItem().equals("AMD AMF Encoder"))
					{
						return " -quality quality" + getAmfQualityOptions();
					}
					else
						return " -tune " + Main.comboForceTune.getSelectedItem().toString().replace("uhq", "5");
		        }
				else if (comboAccel.getSelectedItem().equals("Vulkan Video"))
				{
					if (caseQMax.isSelected())
					{
						return " -tune hq";
					}
					else
						return " -tune " + Main.comboForceTune.getSelectedItem().toString();
				}
				//CPU tuning is handled from setparams
				
				break;
		}
		
		return "";
	}
	
	private static String getNvencQualityOptions()
	{
	    int series = LibraryUtils.getNvidiaSeries();

	    switch (series)
	    {
	        case 600:
	        case 700:
	            return "";

	        case 900:
	        case 1000:
	        case 1600:

	            if (comboFonctions.getSelectedItem().toString().equals("H.264"))
	            {
	                //temporal AQ is supported.
	                return " -rc-lookahead 32 -temporal-aq 1";
	            }
	            else if (comboFonctions.getSelectedItem().toString().equals("H.265"))
	            {
	                //use Spatial AQ for maximum series-wide compatibility.
	                return " -rc-lookahead 32 -spatial-aq 1 -aq-strength 8";
	            }

	            return "";

            default:
                //RTX 20 and newer.
                if (series >= 2000)
                    return " -rc-lookahead 32 -temporal-aq 1";

                return "";
	    }
	}
	
	private static String getAmfQualityOptions()
	{
	    int series = LibraryUtils.getAmdSeries();

	    if (series >= 5000)
	    {
	    	if (comboFonctions.getSelectedItem().toString().equals("AV1"))
        	{
        		return " -preanalysis true -pa_lookahead_buffer_depth 32";
        	}
        	else
        		return " -preanalysis true -vbaq true -pa_lookahead_buffer_depth 32";
	    }
	    else 
	    	return "";
	}

	public static String setInterlace() {	
		
		switch (comboFonctions.getSelectedItem().toString())
		{
			case "MPEG-1":
			case "MPEG-2":
		
				if (FFprobe.interlaced.equals("1") && caseForcerDesentrelacement.isSelected() == false && comboFilter.getSelectedIndex() == 1)
		        {               
		            if (FFprobe.interlaced.equals("1") && FFprobe.fieldOrder.equals("1")) //Invert fields
		            	return " -field_order bt -flags +ildct";                    	
		            else
		            	return " -flags +ildct";	
		        }
				
				break;
				
			case "Apple ProRes":
			case "GoPro CineForm":
			case "QT Animation":
			case "Uncompressed":
		
		        if (caseForcerProgressif.isSelected())
				{
		        	return " -field_order progressive";  
		    	}
		        else if (FFprobe.interlaced.equals("1") || caseForcerEntrelacement.isSelected())
		        {               	
		          if ((FFprobe.interlaced.equals("1") && FFprobe.fieldOrder.equals("1")) || caseForcerInversion.isSelected()) //Invert fields
		        	  return " -field_order bt";                    	
		          else
		        	  return " -field_order tt"; 
		        }		
	        
	        	break;
	        		        
			case "DNxHD":
				
				if (FFprobe.interlaced.equals("1") && caseForcerProgressif.isSelected() == false || caseForcerEntrelacement.isSelected())
		        {        					
		            //Interlacing only for 50i          	 
		            switch (comboFilter.getSelectedItem().toString())
		            {
		            	case "120":
		            	case "185":
		            	case "185 X":	
		                    if ((FFprobe.interlaced.equals("1") && FFprobe.fieldOrder.equals("1")) || caseForcerInversion.isSelected()) //Invert fields
		                    	return " -field_order bt -flags +ildct";                    	
		                    else
		                    	return " -flags +ildct";			                   	
		            }
		        }
				
				break;
			
			case "AVC-Intra 100":
			case "FFV1":
			case "HAP":
			case "XAVC":
			case "XAVC Long GOP":
			case "XDCAM HD422":
			case "XDCAM HD 35":				
				
				if (FFprobe.interlaced.equals("1") && caseForcerProgressif.isSelected() == false || caseForcerEntrelacement.isSelected())
				{
					return " -flags +ildct+ilme";
				}
				
				break;
			
			case "DVD":
				
				if (caseForcerProgressif.isSelected() == false)
				{
					return " -flags +ildct";
				}
				
				break;
		}
        
		return "";
	}
		
	public static String setGOP() {
		
		switch (comboFonctions.getSelectedItem().toString())
		{
			case "AV1":
			case "H.264":
			case "H.265":
			case "H.266":
			case "VP8":
			case "VP9":
			case "MPEG-1":
			case "MPEG-2":
			case "Theora":
			case "Blu-ray":
		       
				if (caseGOP.isSelected())
		        {
		        	return " -g " + Main.gopSize.getText();
		        }
		        
		        break;
		}
       
        return "";
	}
		
	public static String setCABAC() {
		        
        if (caseCABAC.isSelected())
        {
        	return " -coder:v vlc";
        }
        
        return "";
	}
	
	private static boolean useVariableFrameRateDecimation() {

		if (caseDecimate.isSelected() == false || caseConform.isSelected() || caseForcerEntrelacement.isSelected())
		{
			return false;
		}

		String sync = Settings.comboSync.getSelectedItem().toString();
		if (sync.equals("auto") == false && sync.equals("vfr") == false && sync.equals("passthrough") == false)
		{
			return false;
		}

		String extension = comboFilter.getSelectedItem().toString();
		if (extension.equals(".mp4") == false && extension.equals(".mov") == false
			&& extension.equals(".mkv") == false && extension.equals(".webm") == false)
		{
			return false;
		}

		switch (comboFonctions.getSelectedItem().toString())
		{
			case "AV1":
			case "H.264":
			case "H.265":
			case "H.266":
			case "VP8":
			case "VP9":
				return true;
		}

		return false;
	}

	public static String setDecimate(String filterComplex) {
	
		if (caseDecimate.isSelected())
		{			
			if (filterComplex != "") filterComplex += ",";	
			
			// Keep the original timestamps for VFR output so audio stays in sync.
			filterComplex += useVariableFrameRateDecimation() ? "mpdecimate" : "mpdecimate,setpts=N/FRAME_RATE/TB";
		}

		return filterComplex;
	}
	
	public static String setConform(String filterComplex) {		
		
		if (caseConform.isSelected() && comboConform.getSelectedItem().toString().equals(language.getProperty("conformByBlending")))
		{
			float newFPS = Float.valueOf(comboFPS.getSelectedItem().toString().replace(",", "."));
			
			float FPS = FFprobe.currentFPS;
			if (caseEnableSequence.isSelected())
				FPS = Float.valueOf(caseSequenceFPS.getSelectedItem().toString().replace(",", "."));
			
			if (FPS != newFPS)
			{	           
				if (Libplacebo.useLibplaceboFilters && Libplacebo.checkLibplaceboFilter(filterComplex))
				{
					filterComplex = Libplacebo.setLibplaceboFilter(filterComplex, "fps=" + newFPS + ":frame_mixer=linear");
				}
				else
				{
					if (filterComplex != "") filterComplex += ",";       
					
					filterComplex += "minterpolate=fps=" + newFPS + ":mi_mode=blend";
				}
			}
		}
		
		return filterComplex;
	}
	
	public static String setInterpolation(String filterComplex) {
		
		if (caseConform.isSelected() && comboConform.getSelectedItem().toString().equals(language.getProperty("conformByInterpolation")))
		{		            		
			float newFPS = Float.parseFloat((comboFPS.getSelectedItem().toString()).replace(",", "."));  
				
			if (filterComplex != "") filterComplex += ",";
			
			filterComplex += "minterpolate=fps=" + newFPS;    	        
		}

		return filterComplex;
	}
	
	public static String setSlowMotion(String filterComplex) {
		
		if (caseConform.isSelected() && comboConform.getSelectedItem().toString().equals(language.getProperty("conformBySlowMotion")))
        {		            		
        	float newFPS = Float.parseFloat((comboFPS.getSelectedItem().toString()).replace(",", "."));  
        		
            if (filterComplex != "") filterComplex += ",";
            
            filterComplex += "minterpolate=fps=" + newFPS + ",setpts=" + (newFPS / FFprobe.currentFPS) + "*PTS";            
        }
		
		return filterComplex;
	}

	public static String setPTS(String filterComplex) {
		
		if (caseConform.isSelected() && (comboConform.getSelectedItem().toString().equals(language.getProperty("conformBySpeed"))
		|| comboConform.getSelectedItem().toString().equals(language.getProperty("conformByReverse"))))
        {		            		
        	float newFPS = Float.parseFloat((comboFPS.getSelectedItem().toString()).replace(",", "."));
                    	
            if (filterComplex != "") filterComplex += ",";
            	
            filterComplex += "setpts=" + (FFprobe.currentFPS / newFPS) + "*PTS";   

    		if (comboConform.getSelectedItem().toString().equals(language.getProperty("conformByReverse")))		            		
    			filterComplex += ",reverse";   			
        }
		
		return filterComplex;
	}	

	public static String setFramerate(boolean mxfCompatible) {
		
		if (caseForcerEntrelacement.isSelected() && caseConform.isSelected() && comboFPS.getSelectedItem().toString().equals("50"))
		{
			return " -r 25";
		}
		else if (caseForcerEntrelacement.isSelected() && caseConform.isSelected() && comboFPS.getSelectedItem().toString().equals("59,94"))
		{
			if (mxfCompatible)
			{
				return " -r 30000/1001";
			}
			else
				return " -r 29.97";
		}
		else if (caseForcerEntrelacement.isSelected() && caseConform.isSelected() && comboFPS.getSelectedItem().toString().equals("60"))
		{
			return " -r 30";
		}
		else if (caseConform.isSelected() && comboConform.getSelectedItem().toString().equals(language.getProperty("conformBySlowMotion")))
		{
			return " -r " + FFprobe.currentFPS;
		}
		else if (caseConform.isSelected())
		{
			if (comboFPS.getSelectedItem().toString().equals("59,94"))
			{
				return " -r 60000/1001";
			}
			else if (comboFPS.getSelectedItem().toString().equals("29,97"))
			{
				return " -r 30000/1001";
			}
			else if (comboFPS.getSelectedItem().toString().equals("23,98"))
			{
				return " -r 24000/1001";
			}
						
			return " -r " + Float.parseFloat((comboFPS.getSelectedItem().toString()).replace(",", "."));            
		}
		else if (inputDeviceIsRunning)
		{
			return " -fps_mode vfr";
		}
		else if (useVariableFrameRateDecimation())
		{
			return ""; // Do not force the nominal frame rate on VFR output.
		}
		
		if (caseForcerDesentrelacement.isSelected() && (lblTFF.getText().contains("x2") || comboForcerDesentrelacement.getSelectedItem().toString().equals("detelecine")))
		{
			//Null	
		}
		else if (Settings.comboSync.getSelectedItem().toString().equals("auto"))
		{
			if (FFprobe.currentFPS == 59.94f)
			{
				return " -r 60000/1001";
			}
			else if (FFprobe.currentFPS == 29.97f)
			{
				return " -r 30000/1001";
			}
			else if (FFprobe.currentFPS == 23.98f)
			{
				return " -r 24000/1001";
			}
		}
		
		return "";
	}

	public static String setForceTFF(String filterComplex) {
		
		if (caseForcerEntrelacement.isSelected()
		|| (comboFonctions.getSelectedItem().toString().equals("DVD") && caseForcerProgressif.isSelected() == false))
		{		
			if (filterComplex != "") filterComplex += ",";
			
			filterComplex += "setfield=tff";
		}
		
		return filterComplex;		
	}	
	
	public static String setInterlace50p(String filterComplex) {
		
		switch (comboFonctions.getSelectedItem().toString())
		{
			case "Apple ProRes":	
			case "AVC-Intra 100":
			case "DNxHD":
			case "XAVC":
			case "XAVC Long GOP":
			case "XDCAM HD422":
			case "XDCAM HD 35":
			case "FFV1":
			case "GoPro CineForm":
			case "HAP":
			case "QT Animation":
			case "Uncompressed":
			case "Blu-ray":
			case "H.264":
			case "H.265":
			case "H.266":
				
				if (caseForcerEntrelacement.isSelected())
				{			
					if (caseConform.isSelected() && comboConform.getSelectedItem().toString().equals(language.getProperty("conformBySlowMotion")) == false)
					{
						if (caseConform.isSelected() && Float.valueOf(comboFPS.getSelectedItem().toString().replace(",", ".")) >= 50.0f)
						{
							if (filterComplex != "") filterComplex += ",";
							
							filterComplex += "format=yuv444p,interlace";
						}
					}
					else if (FFprobe.currentFPS == 50.0f || FFprobe.currentFPS == 59.94f || FFprobe.currentFPS == 60.0f)
					{
						if (filterComplex != "") filterComplex += ",";
						
						filterComplex += "format=yuv444p,interlace";
					}						
				}
				
				break;
		}
				
		return filterComplex;
	}
	
	public static String setAlpha(String filterComplex) {
		
		if (caseAlpha.isSelected() && comboAlpha.getSelectedIndex() == 1)
		{
			if (filterComplex != "") filterComplex += ",";
			
			filterComplex += "premultiply=inplace=1";
		}
		
		return filterComplex;		
	}
	
	public static String setOPATOM(String audio) {
		
		if (caseOPATOM.isSelected())
		{
			return audio;
		}
					
		return "";
	}

	public static String setFlags(String fileName) { 
		
		String flags = "";
		
		if (Settings.comboSync.getSelectedItem().equals("auto") == false)
		{
			flags += " -fps_mode " + Settings.comboSync.getSelectedItem();	
		}
		else if (useVariableFrameRateDecimation() && inputDeviceIsRunning == false)
		{
			flags += " -fps_mode vfr";
		}
		
		if (caseGamma.isSelected())
		{
			flags += " -movflags write_colr+write_gama -mov_gamma " + comboGamma.getSelectedItem().toString();
		}
		
		switch (comboFonctions.getSelectedItem().toString())
		{	
			case "H.265":	
				
				flags += " -tag:v hvc1";				
				break;			
				
			case "H.264":
			case "VP8":
			case "VP9":
								
				if (caseFastStart.isSelected() && (comboFilter.getSelectedItem().toString().equals(".mp4") || comboFilter.getSelectedItem().toString().equals(".mov")))
					flags += " -movflags faststart";

				break;	
			
			case "DVD":
				
				flags += " -f dvd";				
				break;
			
			case "MPEG-1":
			case "MPEG-2":
			case "MJPEG":
			case "Theora":
			case "WMV":
			case "Xvid":
				
				break;
			
			case "Apple ProRes":
				
				flags += " -metadata:s " + '"' + "encoder=" + comboFonctions.getSelectedItem().toString() + " " + comboFilter.getSelectedItem().toString() + '"' + " -vendor apl0 -flags bitexact";		
				break;
				
			case "AVC-Intra 100":
			case "XAVC":
			case "XAVC Long GOP":
				
				flags += " -f mxf";				
				break;		
		}
				
		return flags;
	}
	
	public static String setOptions() {
		
		String options = "";
		
		if (comboAccel.getSelectedItem().equals(language.getProperty("aucune").toLowerCase()))
		{			
			switch (comboFonctions.getSelectedItem().toString())
			{
				case "H.264":
			
			        if (caseForcerEntrelacement.isSelected())
			        {
			        	options += "tff=1";
			        }
			        	
		        	if (lblVBR.getText().equals("CBR"))
			        {
		        		if (options != "")
							options += ":";
		        		
			        	options += "nal-hrd=cbr:force-cfr=1";
			        }
			        
			        //Custom params
					if (caseEncoderParams.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += textEncoderParams.getText();
					}
					
					if (options != "")
					{
						options = " -x264-params " + '"' + options + '"';
					}
			        
		        	break;
		        
				case "H.265":
							
					//Interlacing
					if (caseForcerEntrelacement.isSelected())
			        {
			        	options += "interlace=1";
			            
			        }
					
					/*Alpha
					if (caseAlpha.isSelected())
					{
						if (options != "") options += ":";
						
						options += "alpha=1";
					}*/
					
					//GOP
					if (caseGOP.isSelected())
			        {
			        	if (options != "") options += ":";
			        	
			    		options += "keyint=" + gopSize.getText();
			    		
			        }
			        
					//Bitrate mode
					if (lblVBR.getText().equals("CBR"))
			        {
						if (options != "") options += ":";
						
			        	options += "strict-cbr=1";
			        }		        
			        else if (lblVBR.getText().equals("CQ") && debitVideo.getSelectedItem().toString().equals("0"))
			        {
			        	if (options != "") options += ":";
			        	
			        	options += "lossless=1";
			        }
					
					//HDR
					if (grpColorimetry.isVisible() && caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("HDR"))
					{
						if (options != "") options += ":";
						
						String PQorHLG = "smpte2084";
						if (comboColorspace.getSelectedItem().toString().contains("HLG"))
							PQorHLG = "arib-std-b67";
						
						if (comboHDRvalue.getSelectedItem().toString().equals("auto") == false)
						{
							FFprobe.HDRmax = Integer.parseInt(comboHDRvalue.getSelectedItem().toString().replace(" nits", ""));
						}
						
						if (comboCLLvalue.getSelectedItem().toString().equals("auto") == false)
						{
							FFprobe.maxCLL = Integer.parseInt(comboCLLvalue.getSelectedItem().toString().replace(" nits", ""));
						}
						
						if (comboFALLvalue.getSelectedItem().toString().equals("auto") == false)
						{
							FFprobe.maxFALL = Integer.parseInt(comboFALLvalue.getSelectedItem().toString().replace(" nits", ""));
						}
						
						options += "colorprim=bt2020:transfer=" + PQorHLG + ":colormatrix=bt2020nc:master-display=G(13250,34500)B(7500,3000)R(34000,16000)WP(15635,16450)L(" + (int) FFprobe.HDRmax * 10000 + "," + FFprobe.HDRmin * 10000 + "):max-cll=" + FFprobe.maxCLL + "," + FFprobe.maxFALL;
					}
					
					//Levels
					if (caseForceLevel.isSelected())
			        {
						if (options != "") options += ":";
						
						options += "level=" + comboForceLevel.getSelectedItem().toString();
			        }
					
					//Custom params
					if (caseEncoderParams.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += textEncoderParams.getText();
					}
					
					if (options != "")
					{
						options = " -x265-params " + '"' + options + '"';
					}
									
					break;
					
				case "H.266":

					//Custom params
					if (caseEncoderParams.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += textEncoderParams.getText();
					}
					
					if (options != "")
					{
						options = " -vvenc-params " + '"' + options + '"';
					}
									
					break;
					
				case "AV1":
										
					if (lblVBR.getText().equals("CQ") == false)
					{
						options += "enable-force-key-frames=0";
					}
					
					if (caseFastDecode.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += "fast-decode=" + comboFastDecode.getSelectedItem().toString();
					}
					
					if (caseVarianceBoost.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += "enable-variance-boost=1:variance-boost-strength=" + comboVarianceBoost.getSelectedItem().toString();
					}
					
					if (caseForceTune.isSelected())
					{
						if (options != "")
							options += ":";
							
						options += "tune=" + comboForceTune.getSelectedIndex();
					}
					
					if (caseFilmGrain.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += "film-grain=" + comboFilmGrain.getSelectedIndex();
					}
					
					if (caseFilmGrainDenoise.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += "film-grain-denoise=" + comboFilmGrainDenoise.getSelectedIndex();
					}
					
					//HDR
					if (grpColorimetry.isVisible() && caseColorspace.isSelected() && comboColorspace.getSelectedItem().toString().contains("HDR"))
					{
						if (options != "")
							options += ":";
						
						String PQorHLG = "16";
						if (comboColorspace.getSelectedItem().toString().contains("HLG"))
							PQorHLG = "18";
						
						if (comboHDRvalue.getSelectedItem().toString().equals("auto") == false)
						{
							FFprobe.HDRmax = Integer.parseInt(comboHDRvalue.getSelectedItem().toString().replace(" nits", ""));
						}
						
						if (comboCLLvalue.getSelectedItem().toString().equals("auto") == false)
						{
							FFprobe.maxCLL = Integer.parseInt(comboCLLvalue.getSelectedItem().toString().replace(" nits", ""));
						}
						
						if (comboFALLvalue.getSelectedItem().toString().equals("auto") == false)
						{
							FFprobe.maxFALL = Integer.parseInt(comboFALLvalue.getSelectedItem().toString().replace(" nits", ""));
						}
						
						options += "input-depth=10:color-primaries=9:transfer-characteristics=" + PQorHLG + ":matrix-coefficients=9:mastering-display=G(0.265,0.69)B(0.15,0.06)R(0.68,0.32)WP(0.3127,0.329)L(" + (int) FFprobe.HDRmax + "," + FFprobe.HDRmin + "):content-light=" + FFprobe.maxCLL + "," + FFprobe.maxFALL + ":enable-hdr=1";
					}
					
					//Custom params
					if (caseEncoderParams.isSelected())
					{
						if (options != "")
							options += ":";
						
						options += textEncoderParams.getText();
					}
					
					if (options != "")
					{
						options = " -svtav1-params " + '"' + options + '"';
					}
					
					break;
			}
		}
		
		return options;
	}

}
