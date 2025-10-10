#!/bin/bash
#init conda
conda_root=$(dirname $(which conda))
conda_root=$(dirname $conda_root)
conda_profile_path="$conda_root/etc/profile.d/conda.sh"
echo "conda profile path: $conda_profile_path"
source $conda_profile_path

echo "inputed args: $*"

R1=""
R2=""
args=""
outputDir=""
prefix=""
#parse args
while [[ $# -gt 0 ]]; do
	key="$1"
	if [[ $key == "-R1" ]]; then
		R1="$2"
		if [[ $R1 == -* || $R1 == --* ]]; then
			R1=""
			#remove treated arg
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "-R2" ]]; then
		R2="$2"
		if [[ $R2 == -* || $R2 == --* ]]; then
			R2=""
			shift 1
		else 
			shift 2
		fi
	else 
		if [[ $key == "-o" ]]; then
			outputDir="$2"
			if [[ $outputDir == -* || $outputDir == --* ]]; then
				outputDir=""
			fi
		elif [[ $key == "-p" ]]; then
			prefix="$2"
			if [[ $prefix == -* || $prefix == --* ]]; then
			prefix=""
		fi
		args+=" $key "
		shift 1
	fi
done

#launch trim_galore
conda activate trim-galore
trim_galore $args --gzip $R1 $R2

if [[ "${outputDir: -1}" == "/" ]]; then
	#detect the last char of the string equals "/"
	#if yes, then delete the char "/"
	outputDir="${outputDir%/}"
fi

#rename outputed files
if [[ -f "$outputDir/${prefix}_val_1.fq.gz" ]]; then
	mv "$outputDir/${prefix}_val_1.fq.gz" "$outputDir/$prefix.val.1.fq.gz"
fi
if [[ -f "$outputDir/${prefix}_val_2.fq.gz" ]]; then
	mv "$outputDir/${prefix}_val_2.fq.gz" "$outputDir/$prefix.val.2.fq.gz"
fi
if [[ -f "$outputDir/${prefix}_trimmed.fq.gz" ]]; then
	mv "$outputDir/${prefix}_trimmed.fq.gz" "$outputDir/$prefix.trimmed.fq.gz"
fi


