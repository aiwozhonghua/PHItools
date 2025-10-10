#!/bin/bash
#launch cgview

#init conda
#init conda
conda_root=$(dirname $(which conda))
conda_root=$(dirname $conda_root)
conda_profile_path="$conda_root/etc/profile.d/conda.sh"
source $conda_profile_path

sequence=""
outputDir=""
prefix=""
scriptArgs=""
cgviewArgs=""

cgviewArgArray=("-A" "-c" "-D" "-H" "-I" "-r" "-R" "-U" "-W" "-z")

#1. parse args
while [[ $# -gt 0 ]]; do
  key="$1"

  # check  if the arg belong to cgview
  if printf "%s\n" "${cgviewArgArray[@]}" | grep -qw "$key" ; then
    cgviewArgs+=" $key "
    value="$2"
    if [[ $value == -* || $value == --* ]]; then
      value=""
      shift 1
    else
      shift 2
    fi
    cgviewArgs+=" $value "
  elif [[ $key == "-sequence" ]]; then
    sequence="$2"
    if [[ $sequence == -* || $sequence == --* ]]; then
      sequence=""
      #remove treated arg
      shift 1
    else
      shift 2
    fi
  elif [[ $key == "-output" ]]; then
    outputDir="$2"
    if [[ $outputDir == -* || $outputDir == --* ]]; then
          outputDir=""
          #remove treated arg
          shift 1
        else
          shift 2
        fi
  elif [[ $key == "-prefix" ]]; then
     prefix="$2"
     if [[ $prefix == -* || $prefix == --* ]]; then
           prefix=""
           #remove treated arg
           shift 1
         else
           shift 2
         fi
  else
    # other args belongs to script
    scriptArgs+=" $key "
    shift 1
  fi
done
# generate completed args for script and cgview, respectively
if [[ "${outputDir: -1}" == "/" ]]; then
	#detect the last char of the string equals "/"
	#if yes, then delete the char "/"
	outputDir="${outputDir%/}"
fi

#2. launch cgview_xml_builder.pl, convert gbk file to xml file
conda activate cgview
xmlPath="$outputDir/$prefix.xml"
scriptArgs="-sequence $sequence -output $xmlPath $scriptArgs"
echo "cgview_xml_builder.pl args: $scriptArgs"
perl ./modules/binaries/cgview/cgview_xml_builder.pl $scriptArgs

#3. convert xml file to image file by using cgview.jar
outputJPG="$outputDir/$prefix.jpg"
./jdk-23.0.2/bin/java -jar ./modules/binaries/cgview/cgview.jar -i $xmlPath -o $outputJPG -f jpg $cgviewArgs
outputPNG="$outputDir/$prefix.png"
./jdk-23.0.2/bin/java -jar ./modules/binaries/cgview/cgview.jar -i $xmlPath -o $outputPNG -f png $cgviewArgs
outputSVG="$outputDir/$prefix.svg"
./jdk-23.0.2/bin/java -jar ./modules/binaries/cgview/cgview.jar -i $xmlPath -o $outputSVG -f svg $cgviewArgs
