#!/bin/bash
#launch trimmomatic

echo "inputed args: $*"

#1. get, parse, and convert args
args=""
R1=""
R2=""
outputDir=""
prefix=""
mode=""
phred=""
illuminaclip=""
mismatch=""
keepBothReads=""
leading=""
trailing=""
slidingwindow=""
minlen=""
crop=""
headcrop=""
tophred33=""
tophred64=""

while [[ $# -gt 0 ]]; do
	# if the count of args is greater than zero
	key="$1"
	if [[ $key == "-R1" ]]; then
		# find input arg R1
		R1="$2"
		if [[ $R1 == -* || $R1 == --* ]]; then
			R1=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-R2" ]]; then
		# find input arg R2
		R2="$2"
		if [[ $R2 == -* || $R2 == --* ]]; then
			R2=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-o" ]]; then
		outputDir="$2"
		if [[ $outputDir == -* || $outputDir == --* ]]; then
			outputDir=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-p" ]]; then
		prefix="$2"
		if [[ $prefix == -* || $prefix == --* ]]; then
			prefix="trimmomatic"
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-mode" ]]; then
		mode="$2"
		if [[ $mode == -* || $mode == --* ]]; then
			mode=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-phred" ]]; then
		phred="$2"
		if [[ $phred == -* || $phred == --* ]]; then
			phred=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-illuminaclip" ]]; then
		illuminaclip="$2"
		if [[ $illuminaclip == -* || $illuminaclip == --* ]]; then
			illuminaclip=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-mismatch" ]]; then
		mismatch="$2"
		if [[ $mismatch == -* || $mismatch == --* ]]; then
			mismatch=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-keepBothReads" ]]; then
		keepBothReads="$2"
		if [[ $keepBothReads == -* || $keepBothReads == --* ]]; then
			keepBothReads=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "-leading" ]]; then
		leading="$2"
		if [[ $leading == -* || $leading == --* ]]; then
			leading=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-trailing" ]]; then
		trailing="$2"
		if [[ $trailing == -* || $trailing == --* ]]; then
			trailing=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-slidingwindow" ]]; then
		slidingwindow="$2"
		if [[ $slidingwindow == -* || $slidingwindow == --* ]]; then
			slidingwindow=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-minlen" ]]; then
		minlen="$2"
		if [[ $minlen == -* || $minlen == --* ]]; then
			minlen=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-crop" ]]; then
		crop="$2"
		if [[ $crop == -* || $crop == --* ]]; then
			crop=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-headcrop" ]]; then
		headcrop="$2"
		if [[ $headcrop == -* || $headcrop == --* ]]; then
			headcrop=""
			# remove treated args
			shift 1
		else
			shift 2
		fi
	elif [[ $key == "-tophred33" ]]; then
		tophred33="true"
		# remove treated args
		shift 1
	elif [[ $key == "-tophred64" ]]; then
		tophred64="true"
		# remove treated args
		shift 1
	else
		# if not find input arg
		args+=" $key "
		shift 1
	fi
done

if [[ "${outputDir: -1}" == "/" ]]; then
	#detect the last char of the string equals "/"
	#if yes, then delete the char "/"
	outputDir="${outputDir%/}"
fi

args=" -$phred $args"
args=" $mode $args"
args+=" $R1 "
args+=" $R2 "
if [[ $mode == "PE" ]]; then
	args+=" $outputDir/$prefix.forward.paired.fq.gz "
	args+=" $outputDir/$prefix.forward.unpaired.fq.gz "
	args+=" $outputDir/$prefix.reverse.paired.fq.gz "
	args+=" $outputDir/$prefix.reverse.unpaired.fq.gz "
else 
	args+=" $outputDir/$prefix.forward.paired.fq.gz "
	args+=" $outputDir/$prefix.forward.unpaired.fq.gz "
fi

if [[ $illuminaclip != "" ]]; then
	args+=" ILLUMINACLIP:./modules/binaries/trimmomatic/adapters/$illuminaclip"
fi

if [[ $mismatch != "" ]]; then
	args+=":$mismatch"
fi

if [[ $keepBothReads != "" ]]; then
	args+=":$keepBothReads "

if [[ $leading != "" ]]; then
	args+=" LEADING:$leading "
fi

if [[ $trailing != "" ]]; then 
	args+=" TRAILING:$trailing "
fi

if [[ $slidingwindow != "" ]]; then 
	args+=" SLIDINGWINDOW:$slidingwindow "
fi

if [[ $minlen != "" ]]; then 
	args+=" MINLEN:$minlen "
fi

if [[ $crop != "" ]]; then 
	args+=" CROP:$crop "
fi

if [[ $headcrop != "" ]]; then 
	args+=" HEADCROP:$headcrop "
fi

if [[ $tophred33 = "true" ]]; then 
	args+=" TOPHRED33 "
fi

if [[ $tophred64 == "true" ]]; then 
	args+=" TOPHRED64 "
fi

#2.launch breseq to generate result files
echo "converted args: $args"
./jdk-23.0.2/bin/java -jar ./modules/binaries/trimmomatic/trimmomatic-0.39.jar $args


