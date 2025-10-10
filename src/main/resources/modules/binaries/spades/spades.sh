#!/bin/bash
#init conda
conda_root=$(dirname $(which conda))
conda_root=$(dirname $conda_root)
conda_profile_path="$conda_root/etc/profile.d/conda.sh"
echo "conda profile path: $conda_profile_path"
source $conda_profile_path

echo "inputed args: $*"
#1. get, parse, and convert the inputed args
args=""
R1=""
R2=""
s=""
sanger=""
pacbio=""
nanopore=""
prefix=""
outputDir=""
while [[ $# -gt 0 ]]; do
	key="$1"
	if [[ $key == "-1" ]]; then
		R1="$2"
		if [[ $R1 == -* || $R1 == --* ]]; then
			R1=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "-2" ]]; then
		R2="$2"
		if [[ $R2 == -* || $R2 == --* ]]; then
			R2=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "-s" ]]; then
		s="$2"
		if [[ $s == -* || $s == --* ]]; then
			s=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "--sanger" ]]; then
		sanger="$2"
		if [[ $sanger == -* || $sanger == --* ]]; then
			sanger=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "--pacbio" ]]; then
		pacbio="$2"
		if [[ $pacbio == -* || $pacbio == --* ]]; then
			pacbio=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "--nanopore" ]]; then
		nanopore="$2"
		if [[ $nanopore == -* || $nanopore == --* ]]; then
			nanopore=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	elif [[ $key == "-p" ]]; then
		prefix=$2
		if [[ $prefix == -* || $prefix == --* ]]; then
			prefix=""
			# remove treated args
			shift 1
		else 
			shift 2
		fi
	else 
		if [[ $key == "-o" ]]; then
			outputDir=$2
		fi
		args+=" $key "
		shift 1
	fi
done
inputs=""
if [[ $R1 != "" ]]; then
	inputs+=" -1 $R1 "
fi
if [[ $R2 != "" ]]; then
	inputs+=" -2 $R2 "
fi
if [[ $s != "" ]]; then
	inputs+=" -s $s "
fi
if [[ $sanger != "" ]]; then
	inputs+=" --sanger $sanger "
fi
if [[ $pacbio != "" ]]; then
	inputs+=" --pacbio $pacbio "
fi
if [[ $nanopore != "" ]]; then
	inputs+=" --nanopore $nanopore "
fi
args="$inputs $args"
echo "converted args:$args"
#launch spades
conda activate spades

spades.py $args

# finally, copy result file to target output file
if [[ "${outputDir: -1}" == "/" ]]; then
	#detect the last char of the string equals "/"
	#if yes, then delete the char "/"
	outputDir="${outputDir%/}"
fi
cp -f "$outputDir/contigs.fasta" "$outputDir/$prefix.fasta"
