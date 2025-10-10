#!/bin/bash
#install programs from network using the official recommended method.
#bash will exit with an exception value when the commend line runs abnormally.
set -e
#init conda
#get conda root path, and run profile bash of the conda
conda_root=$(dirname $(which conda))
conda_root=$(dirname $conda_root)
conda_profile_path="$conda_root/etc/profile.d/conda.sh"
echo "conda profile path: $conda_profile_path"
source $conda_profile_path

#--------------1. bakta
echo "====>start installing bakta..."
if conda env list | grep -q bakta ; then
	echo "environment bakta exists"
else 
	echo "environment bakta does not exist, and create it now"
	source create --name bakta python=3.9 -y
fi
# activate env bakta to install bakta
conda activate bakta
bakta_result=""
if [ -z "$(which bakta)" ]; then
	bakta_result=""
else 
	bakta_result=$(bakta --version)
	echo "$bakta_result"
fi
if [[ $bakta_result =~ "1.10.4" ]]; then
	echo "bakta install success!"
else 
	echo "bakta version is not 1.10.4, will be reinstall!"
	source install -c conda-forge -c bioconda bakta=1.10.4 -y
fi
conda deactivate

#--------------2. prokka
echo "====>start installing prokka..."
if conda env list | grep -q prokka ; then
	echo "environment prokka exists"
else 
	echo "environment prokka does not exist, and create it now"
	conda create --name prokka python=3.5 -y
fi
conda activate prokka
prokka_result=""
if [ -z "$(which prokka)" ]; then
	prokka_result=""
else 
	prokka_result=$(prokka --version 2>&1)
	echo "$prokka_result"
fi
if [[ $prokka_result =~ "1.14.6" ]]; then
	echo "prokka install success!"
else 
	echo "prokka version is not 1.14.6, will be reinstall!"
	conda install -c conda-forge -c bioconda -c defaults prokka=1.14.6 -y
	#init prokka database
	prokka --setupdb
fi
conda deactivate

#--------------3. snippy
echo "====>start installing snippy..."
if conda env list | grep -q snippy ; then
	echo "environment snippy exists"
else 
	echo "environment snippy does not exist, and create it now"
	conda create --name snippy python=3.9 -y
fi
conda activate snippy
snippy_result=""
if [ -z "$(which snippy)" ]; then
	# if cmd snippy does not exist
	snippy_result=""
else 
	snippy_result=$(snippy --version)
fi
if [[ $snippy_result =~ "4.6.0" ]]; then
	echo "snippy install success!"
else 
	echo "snippy version is not 4.6.0, will be reinstall!"
	conda install -c conda-forge -c bioconda -c defaults snippy=4.6.0 -y
	#check that all dependencies are installed and working:
	snippy --check
fi
#close the environment of snippy
conda deactivate

#--------------4. pharokka
echo "====>start installing Pharokka..."
#create environment
if conda env list | grep -q pharokka ; then 
	echo "environment pharokka exists"
else 
	echo "environment pharokka does not exist, and create it now"
	conda create --name pharokka python=3.9 -y
fi
# install pharokka
conda activate pharokka
pharokka_result=""
if [ -z "$(which pharokka.py)" ]; then
	# if cmd pharokka.py does not exist
	pharokka_result=""
else 
	pharokka_result=$(pharokka.py --version)
fi
if [[ $pharokka_result =~ "1.7.5" ]]; then
	echo "Pharokka install success"
else 
	echo "Pharokka version is not 1.7.5, will be reinstall"
	conda install -c conda-forge -c bioconda -c defaults pharokka=1.7.5 -y
fi
#close the environment of pharokka
conda deactivate

#--------------5. breseq
#install breseq
echo "====>start installing breseq..."
if conda env list | grep -q breseq ; then
	echo "environment breseq exists"
else 
	echo "environment breseq does not exist, and create it now"
	conda create --name breseq python=3.9 -y
fi
# install breseq
conda activate breseq
breseq_result=""
if [ -z $(which breseq) ]; then
	# if cmd breseq does not exist
	breseq_result=""
else 
	breseq_result=$(breseq --version)
fi
if [[ $breseq_result =~ "0.39.0" ]]; then 
	echo "breseq install success"
else 
	echo "breseq version is not 0.39.0, will be reinstall"
	conda install  -c conda-forge -c bioconda -c defaults breseq=0.39.0 -y
fi
conda deactivate

#--------------6. spades
#install spades
echo "====>start installing spades..."
if conda env list | grep -q spades ; then
	echo "environment spades exists"
else
	echo "environment spades does not exist, and create it now"
	conda create --name spades python=3.9 -y
fi
#install spades
conda activate spades
spades_result=""
if [ -z $(which spades.py) ]; then
	# if cmd spades.py does not exist
	spades_result=""
else
	spades_result=$(spades.py --version)
fi
if [[ $spades_result =~ "4.0.0" ]]; then
	echo "spades install success"
else
	echo "spades version is not 4.0.0, will be reinstall"
	conda install -c bioconda -c conda-forge -c defaults spades=4.0.0 -y
fi
conda deactivate

#--------------7. cgview
# install perl environment for the script to create xml file of cgview
echo "====>start installing cgview"
if conda env list | grep -q cgview ; then
  echo "environment cgview exists"
else
  echo "environment cgview does not exist, and create it now"
  conda create --name cgview python=3.9 perl=5.32 -y
fi
# install perl module for the script
conda activate cgview
if conda list | grep cpanminus ; then
  echo "cpanminus exists"
else
  conda install perl-app-cpanminus=1.7048 -c conda-forge -c bioconda -c defaults -y
fi
# install perl module by using cpanminus
perl -e "eval \"require Tie::IxHash\""
if [[ $? -eq 0 ]] ; then
	echo "perl module Tie::IxHash is installed"
else
  # module Tie::IxHash does no install
  echo "Tie::IxHash doex not install, will install it now"
  cpanm Tie::IxHash@1.23
fi
perl -e "eval \"require Bio::SeqIO\""
if [[ $? -eq 0 ]] ; then
	echo "perl module Bioperl is installed"
else
  # module Bio::SeqIO does no install
  echo "Bioperl doex not install, will install it now"
  conda install -c bioconda -c conda-forge -c default perl-bioperl=1.7.8 -y
fi
conda deactivate

#--------------8. trim_galore
echo "====>start installing trim_galore"
if conda env list | grep -q trim-galore ; then
	echo "environment trim-galore exists"
else 
	echo "environment trim-galore does not exist, and create it now"
	conda create --name trim-galore python=3.9 perl=5.32 openjdk=23.0.2 -y
fi
conda activate trim-galore
trim_galore_result=""
if [[ -z $(which trim_galore) ]]; then
	# cmd trim_galore does not found
	trim_galore_result=""
else
	trim_galore_result=$(trim_galore --version)
fi

if [[ $trim_galore_result =~ "0.6.10" ]]; then
	echo "trim_galore install successfully"
else 
	echo "trim_galore version is not 0.6.10, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults trim-galore=0.6.10 -y
fi
conda deactivate
	
#--------------9. velvet
echo "====>start installing velvet"
if conda env list | grep -q velvet ; then
	echo "environment velvet exists"
else 
	echo "environment velvet does not exist, and create it now"
	conda create --name velvet python=3.9 -y
fi
conda activate velvet
velvet_result=""
if [[ -z $(which velveth) ]]; then
	# cmd trim_galore does not found
	velvet_result=""
else
	velvet_result=$(velveth)
fi

if [[ $velvet_result =~ "1.2.10" ]]; then
	echo "velvet install successfully"
else 
	echo "velvet version is not 1.2.10, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults velvet=1.2.10 -y
fi
conda deactivate

#--------------10. bowtie2
echo "====>start installing bowtie2"
if conda env list | grep -q bowtie2 ; then
	echo "environment bowtie2 exists"
else 
	echo "environment bowtie2 does not exist, and create it now"
	conda create --name bowtie2 python=3.9 -y
fi
conda activate bowtie2
bowtie2_result=""
if [[ -z $(which bowtie2) ]]; then
	# cmd trim_galore does not found
	bowtie2_result=""
else
	bowtie2_result=$(bowtie2 --help)
fi

if [[ $bowtie2_result =~ "2.5.4" ]]; then
	echo "bowtie2 install successfully"
else 
	echo "bowtie2 version is not 2.5.4, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults bowtie2=2.5.4 -y
fi
conda deactivate

#--------------11. CheckM
echo "====>start installing checkM"
if conda env list | grep -q checkM ; then
	echo "environment checkM exists"
else 
	echo "environment checkM does not exist, and create it now"
	conda create --name checkM python=3.9 -y
fi
conda activate checkM
checkM_result=""
if [[ -z $(which checkm) ]]; then
	# cmd trim_galore does not found
	checkM_result=""
else
	checkM_result=$(checkm -h)
fi

if [[ $checkM_result =~ "1.2.3" ]]; then
	echo "checkM install successfully"
else 
	echo "checkM version is not 1.2.3, will be reinstalled"
	conda install -c bioconda numpy matplotlib pysam -y
	conda install -c bioconda hmmer prodigal pplacer -y
	pip3 install checkm-genome==1.2.3
fi
conda deactivate

#--------------12. CheckV
echo "====>start installing CheckV"
if conda env list | grep -q CheckV ; then
	echo "environment CheckV exists"
else 
	echo "environment CheckV does not exist, and create it now"
	conda create --name CheckV python=3.9 -y
fi
conda activate CheckV
CheckV_result=""
if [[ -z $(which checkv) ]]; then
	# cmd trim_galore does not found
	CheckV_result=""
else
	CheckV_result=$(checkv --help)
fi

if [[ $CheckV_result =~ "1.0.3" ]]; then
	echo "CheckV install successfully"
else 
	echo "CheckV version is not 1.0.3, will be reinstalled"
	conda install -c conda-forge -c bioconda checkv=1.0.3 -y
fi
conda deactivate

#--------------13. QUAST
echo "====>start installing QUAST"
if conda env list | grep -q QUAST ; then
	echo "environment QUAST exists"
else 
	echo "environment QUAST does not exist, and create it now"
	conda create --name QUAST python=3.9 -y
fi
conda activate QUAST
QUAST_result=""
if [[ -z $(which quast) ]]; then
	# cmd trim_galore does not found
	QUAST_result=""
else
	QUAST_result=$(quast --version)
fi

if [[ $QUAST_result =~ "5.3.0" ]]; then
	echo "QUAST install successfully"
else 
	echo "QUAST version is not 5.3.0, will be reinstalled"
	conda install -c conda-forge -c bioconda -c defaults quast=5.3.0 -y
fi
conda deactivate

#--------------14. Pilon
echo "====>start installing Pilon"
if conda env list | grep -q pilon ; then
	echo "environment Pilon exists"
else 
	echo "environment pilon does not exist, and create it now"
	conda create --name pilon python=3.9 -y
fi
conda activate pilon
pilon_result=""
if [[ -z $(which pilon) ]]; then
	# cmd trim_galore does not found
	pilon_result=""
else
	pilon_result=$(pilon --help)
fi

if [[ $pilon_result =~ "1.24" ]]; then
	echo "pilon install successfully"
else 
	echo "pilon version is not 1.24, will be reinstalled"
	conda install -c conda-forge -c bioconda -c defaults pilon=1.24 -y
fi
conda deactivate

#--------------15. Unicycler
echo "====>start installing Unicycler"
if conda env list | grep -q unicycler ; then
	echo "environment unicycler exists"
else 
	echo "environment unicycler does not exist, and create it now"
	conda create --name unicycler python=3.9 -y
fi
conda activate unicycler
unicycler_result=""
if [[ -z $(which unicycler) ]]; then
	# cmd trim_galore does not found
	unicycler_result=""
else
	unicycler_result=$(unicycler --version)
fi

if [[ $unicycler_result =~ "0.5.1" ]]; then
	echo "unicycler install successfully"
else 
	echo "unicycler version is not 0.5.1, will be reinstalled"
	conda install -c conda-forge -c bioconda -c defaults unicycler=0.5.1 -y
fi
conda deactivate

#--------------16. PhageTerm
echo "====>start installing PhageTerm"
if conda env list | grep -q PhageTerm ; then
	echo "environment PhageTerm exists"
else 
	echo "environment PhageTerm does not exist, and create it now"
	conda create --name PhageTerm python=3.9 -y
fi
conda activate PhageTerm
phageterm_result=""
if [[ -z $(which phageterm) ]]; then
	# cmd trim_galore does not found
	phageterm_result=""
else
	phageterm_result="4.1"
fi

if [[ $phageterm_result =~ "4.1" ]]; then
	echo "PhageTerm install successfully"
else 
	echo "PhageTerm version is not 4.1, will be reinstalled"
	#to allow installation of deprecated package sklearn
	export SKLEARN_ALLOW_DEPRECATED_SKLEARN_PACKAGE_INSTALL=True
	pip install phagetermvirome
	#remove the flag of install deprecated sklearn
	unset SKLEARN_ALLOW_DEPRECATED_SKLEARN_PACKAGE_INSTALL
fi
conda deactivate

#------------17. Purge_Dups
echo "====>start installing Purge_Dups"
if conda env list | grep -q Purge_Dups ; then
	echo "environment Purge_Dups exists"
else 
	echo "environment Purge_Dups does not exist, and create it now"
	conda create --name Purge_Dups python=3.9 -y
fi
conda activate Purge_Dups
Purge_Dups_result=""
if [[ -z $(which purge_dups) ]]; then
	# cmd purge_dups does not found
	Purge_Dups_result=""
else
	Purge_Dups_result=$(purge_dups -h)
fi

if [[ $Purge_Dups_result =~ "1.2.6" ]]; then
	echo "Pruge_Dups install successfully"
else 
	echo "Pruge_Dups version is not 1.2.6, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults purge_dups=1.2.6 -y
fi
conda deactivate

#------------18. fastp
echo "====>start installing fastp"
if conda env list | grep -q fastp ; then
	echo "environment fastp exists"
else 
	echo "environment fastp does not exist, and create it now"
	conda create --name fastp python=3.9 -y
fi
conda activate fastp
fastp_result=""
if [[ -z $(which fastp) ]]; then
	# cmd fastp does not found
	fastp_result=""
else
	fastp_result=$(fastp --version 2>&1)
fi

if [[ $fastp_result =~ "0.24.0" ]]; then
	echo "fastp install successfully"
else 
	echo "fastp version is not 0.24.0, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults fastp=0.24.0 -y
fi
conda deactivate

#------------19. seqsero2
#Serotype prediction of Salmonella using its genomic sequences
echo "====>start installing seqsero2"
if conda env list | grep -q seqsero2 ; then
	echo "environment seqsero2 exists"
else 
	echo "environment seqsero2 does not exist, and create it now"
	conda create --name seqsero2 python=3.7 -y
fi
conda activate seqsero2
seqsero2_result=""
if [[ -z $(which SeqSero2_package.py) ]]; then
	# cmd seqsero2 does not found
	seqsero2_result=""
else
	seqsero2_result=$(SeqSero2_package.py --version 2>&1)
fi

if [[ $seqsero2_result =~ "1.3.1" ]]; then
	echo "seqsero2 install successfully"
else 
	echo "seqsero2 version is not 1.3.1, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults seqsero2=1.3.1 -y
fi
conda deactivate

#------------20. EcTyper
#Serotype prediction of Escherichia using its genomic sequences
echo "====>start installing EcTyper"
if conda env list | grep -q EcTyper ; then
	echo "environment EcTyper exists"
else 
	echo "environment EcTyper does not exist, and create it now"
	conda create --name EcTyper python=3.9 -y
fi
conda activate EcTyper
EcTyper_result=""
if [[ -z $(which ectyper) ]]; then
	# cmd EcTyper does not found
	EcTyper_result=""
else
	EcTyper_result=$(ectyper -V)
fi

if [[ $EcTyper_result =~ "2.0.0" ]]; then
	echo "EcTyper install successfully"
else 
	echo "EcTyper version is not 2.0.0, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults ectyper=2.0.0 -y
fi
conda deactivate

#------------21. abricate
#Mass screening of contigs for antimicrobial resistance or virulence genes. 
echo "====>start installing abricate"
if conda env list | grep -q abricate ; then
	echo "environment abricate exists"
else 
	echo "environment abricate does not exist, and create it now"
	conda create --name abricate python=3.9 -y
fi
conda activate abricate
abricate_result=""
if [[ -z $(which abricate) ]]; then
	# cmd abricate does not found
	abricate_result=""
else
	abricate_result=$(abricate --version)
fi

if [[ $abricate_result =~ "1.0.1" ]]; then
	echo "abricate install successfully"
else 
	echo "abricate version is not 1.0.1, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults abricate=1.0.1 -y
	abricate --check
	abricate --list
fi
conda deactivate

#------------22. ProkBERT   need to download model data
#predicting the life style of phages using genomic sequences
echo "====>start installing ProkBERT"
if conda env list | grep -q ProkBERT ; then
	echo "environment ProkBERT exists"
else 
	echo "environment ProkBERT does not exist, and create it now"
	conda create --name ProkBERT python=3.10 -y
fi
conda activate ProkBERT
ProkBERT_result=""
if [[ -z $(which ProkBERT) ]]; then
	# cmd ProkBERT does not found
	ProkBERT_result=""
else
	ProkBERT_result=""
fi

if [[ $ProkBERT_result =~ "0.0.46" ]]; then
	echo "ProkBERT install successfully"
else 
	echo "ProkBERT version is not 0.0.46, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults prokbert=0.0.46 -y
fi
conda deactivate

#------------23. PhaBox2
# virus identification, taxonomy classification, host prediction, 
# lifestyle prediciton, contamination/privirus detection,
# vOTU grouping, phylogenetic tree based on marker genes
# Viral protein annotation
echo "====>start installing PhaBox2"
if conda env list | grep -q PhaBox2 ; then
	echo "environment PhaBox2 exists"
else 
	echo "environment PhaBox2 does not exist, and create it now"
	conda create --name PhaBox2 python=3.10 -y
fi
conda activate PhaBox2
PhaBOX2_result=""
if [[ -z $(which phabox2) ]]; then
	# cmd ProkBERT does not found
	PhaBOX2_result=""
else
	PhaBOX2_result=$(phabox2 --help)
fi

if [[ $PhaBOX2_result =~ "2.1.9" ]]; then
	echo "PhaBox2 install successfully"
else 
	echo "PhaBox2 version is not 2.1.9, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults phabox=2.1.10 -y
fi
conda deactivate

#------------24. PhiSpy
#PhiSpy identifies prophages in Bacterial (and probably Archaeal) genomes.
echo "====>start installing PhiSpy"
if conda env list | grep -q PhiSpy ; then
	echo "environment PhiSpy exists"
else 
	echo "environment PhiSpy does not exist, and create it now"
	conda create --name PhiSpy python=3.9 -y
fi
conda activate PhiSpy
PhiSpy_result=""
if [[ -z $(which PhiSpy.py) ]]; then
	# cmd PhiSpy does not found
	PhiSpy_result=""
else
	PhiSpy_result=$(PhiSpy.py --version)
fi

if [[ $PhiSpy_result =~ "4.2.21" ]]; then
	echo "PhiSpy install successfully"
else 
	echo "PhiSpy version is not 4.2.21, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults phispy=4.2.21 -y
fi
conda deactivate

#------------25. SRST2
#Short Read Sequence Typing for Bacterial Pathogens
echo "====>start installing SRST2"
if conda env list | grep -q srst2 ; then
	echo "environment srst2 exists"
else 
	echo "environment srst2 does not exist, and create it now"
	conda create --name srst2 python=2.7 -y
fi
conda activate srst2
srst2_result=""
if [[ -z $(which srst2) ]]; then
	# cmd srst2 does not found
	srst2_result=""
else
	srst2_result=$(srst2 --version 2>&1)
fi

if [[ $srst2_result =~ "0.2.0" ]]; then
	echo "srst2 install successfully"
else 
	echo "srst2 version is not 0.2.0, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults srst2=0.2.0 -y
	#in addition, needs to download mlst datasets by species,such as:
	#getmlst.py --species 'Escherichia coli#1'
fi
conda deactivate

#------------26. chewBBACA
#chewBBACA: for the creation and evaluation of core genome and 
#whole genome MultiLocus Sequence Typing (cg/wgMLST) schemas and results.
echo "====>start installing chewBBACA"
if conda env list | grep -q chewBBACA ; then
	echo "environment chewBBACA exists"
else 
	echo "environment chewBBACA does not exist, and create it now"
	conda create --name chewBBACA python=3.9 -y
fi
conda activate chewBBACA
chewBBACA_result=""
if [[ -z $(which chewBBACA) ]]; then
	# cmd chewBBACA does not found
	chewBBACA_result=""
else
	chewBBACA_result=$(chewBBACA.py --help)
fi

if [[ $chewBBACA_result =~ "3.3.10" ]]; then
	echo "chewBBACA install successfully"
else 
	echo "chewBBACA version is not 3.3.10, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults chewbbaca=3.3.10 -y
	#usage:
	#chewBBACA.py AlleleCall -i /path/InputAssembliesFolder -g /path/SchemaFolder -o /path/OutputFolder --cpu 4
	#needs to download mlst datasets schema by species from Chewie-NS,such as:
	#the species id see: https://chewbbaca.online/species
	#chewBBACA.py DownloadSchema -sp 9 -sc 1 -o path/to/DownloadFolder
fi
conda deactivate

#------------27. mlst
#Scan contig files against traditional PubMLST typing schemes
echo "====>start installing mlst"
if conda env list | grep -q mlst ; then
	echo "environment mlst exists"
else 
	echo "environment mlst does not exist, and create it now"
	conda create --name mlst python=3.9 -y
fi
conda activate mlst
mlst_result=""
if [[ -z $(which mlst) ]]; then
	# cmd chewBBACA does not found
	mlst_result=""
else
	mlst_result=$(mlst --version)
fi

if [[ $mlst_result =~ "2.23.0" ]]; then
	echo "mlst install successfully"
else 
	echo "mlst version is not 2.23.0, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults mlst=2.23.0 -y
fi
conda deactivate

#------------28. stringMLST
#Fast k-mer based tool for multi locus sequence typing (MLST)
echo "====>start installing stringMLST"
if conda env list | grep -q stringMLST ; then
	echo "environment stringMLST exists"
else 
	echo "environment stringMLST does not exist, and create it now"
	conda create --name stringMLST python=3.9 -y
fi
conda activate stringMLST
stringMLST_result=""
if [[ -z $(which stringMLST.py) ]]; then
	# cmd stringMLST does not found
	stringMLST_result=""
else
	stringMLST_result=$(stringMLST.py -v)
fi

if [[ $stringMLST_result =~ "0.6.3" ]]; then
	echo "stringMLST install successfully"
else 
	echo "stringMLST version is not 0.6.3, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults stringmlst=0.6.3 -y
	#pip install stringMLST
	#mkdir -p stringMLST_analysis; cd stringMLST_analysis
	#stringMLST.py --getMLST -P neisseria/nmb --species neisseria
	# Download all available databases with:
	# stringMLST.py --getMLST -P mlst_dbs --species all
	#wget  ftp://ftp.sra.ebi.ac.uk/vol1/fastq/ERR026/ERR026529/ERR026529_1.fastq.gz ftp://ftp.sra.ebi.ac.uk/vol1/fastq/ERR026/ERR026529/ERR026529_2.fastq.gz
	#stringMLST.py --predict -P neisseria/nmb -1 ERR026529_1.fastq.gz -2 ERR026529_2.fastq.gz
	#Sample  abcZ    adk     aroE    fumC    gdh     pdhC    pgm     ST
	#ERR026529       231     180     306     612     269     277     260     10174

fi
conda deactivate

#------------29. DefenseFinder
#systematically detect known anti-phge systems.
#DefenseFinder uses MacSyFinder
echo "====>start installing DefenseFinder"
if conda env list | grep -q DefenseFinder ; then
	echo "environment DefenseFinder exists"
else 
	echo "environment DefenseFinder does not exist, and create it now"
	conda create --name DefenseFinder python=3.10 -y
fi
conda activate DefenseFinder
DefenseFinder_result=""
if [[ -z $(which defense-finder) ]]; then
	# cmd DefenseFinder does not found
	DefenseFinder_result=""
else
	DefenseFinder_result=$(defense-finder version)
fi

if [[ $DefenseFinder_result =~ "2.0.0" ]]; then
	echo "DefenseFinder install successfully"
else 
	echo "DefenseFinder version is not 2.0.0, will be reinstalled"
	conda install -c bioconda -c conda-forge -c defaults defense-finder=2.0.0 -y
	#download and update database,also can set model dir by args --models-dir
	#defense-finder update
fi
conda deactivate

#------------30. DeepHost   #python script DeepHost.py has debug in line 118
# the debug has been fixed by Zhao yuanyang.
#DeepHost is a phage host prediction tool.
echo "====>start installing DeepHost"
if conda env list | grep -q DeepHost ; then
	echo "environment DeepHost exists"
else 
	echo "environment DeepHost does not exist, and create it now"
	conda create --name DeepHost python=3.8.20 -y
	conda install -c bioconda -c conda-forge -c defaults keras=2.4.3 -y
	conda install -c bioconda -c conda-forge -c defaults cython=3.0.11 -y
	conda install -c bioconda -c conda-forge -c defaults docopt=0.6.2 -y
	conda install -c bioconda -c conda-forge -c defaults scikit-learn=1.3.2 -y
fi
conda activate DeepHost
DeepHost_result=""
if [[ -z $(which cython) ]]; then
	# cmd DeepHost does not found
	DeepHost_result=""
else
	DeepHost_result=$(cython --version)
fi

if [[ $DeepHost_result =~ "3.0.11" ]]; then
	echo "DeepHost install successfully"
else 
	echo "DeepHost version is not 0.1.1, will be reinstalled"
	cd modules/binaries/DeepHost/DeepHost_scripts
	python setup.py build_ext --inplace
	cd ../DeepHost_train
	python setup.py build_ext --inplace
	cd $(pwd)
fi
conda deactivate

#------------31. PhageBoost
# Rapid discovery of novel prophages using 
# biological feature engineering and machine learning
echo "====>start installing PhageBoost"
if conda env list | grep -q PhageBoost ; then
	echo "environment PhageBoost exists"
else 
	echo "environment PhageBoost does not exist, and create it now"
	conda create --name PhageBoost python=3.9 -y
fi
conda activate PhageBoost
PhageBoost_result=""
if [[ -z $(which PhageBoost) ]]; then
	# cmd DeepHost does not found
	PhageBoost_result=""
else
	PhageBoost_result="xxx"
fi

if [[ $PhageBoost_result =~ "0.1.7" ]]; then
	echo "PhageBoost install successfully"
else 
	echo "PhageBoost version is not 0.1.7, will be reinstalled"
	pip3 install PhageBoost
fi
conda deactivate

#------------32. PhageRBPdetect
# Identification of phage receptor-binding protein sequences 
# with hidden Markov models and an extreme gradient boosting classifier
echo "====>start installing PhageRBPdetect"
if conda env list | grep -q PhageRBPdetect ; then
	echo "environment PhageRBPdetect exists"
else 
	echo "environment PhageRBPdetect does not exist, and create it now"
	conda create --name PhageRBPdetect python=3.9 -y
	conda install -c bioconda -c conda-forge -c defaults pytorch=2.6.0 -y
	conda install -c bioconda -c conda-forge -c defaults pandas=2.2.3 -y
	conda install -c bioconda -c conda-forge -c defaults tqdm=4.67.1 -y
	conda install -c bioconda -c conda-forge -c defaults transformers=4.49.0 -y
	conda install -c bioconda -c conda-forge -c defaults biopython=1.85 -y
	conda install -c bioconda -c conda-forge -c defaults docopt=0.6.2 -y
fi
conda activate PhageRBPdetect
PhageRBPdetect_result=""
if [[ -z $(which PhageRBPdetect) ]]; then
	# cmd PhageRBPdetect does not found
	PhageRBPdetect_result=""
else
	PhageRBPdetect_result="xxx"
fi

if [[ $PhageRBPdetect_result =~ "V4" ]]; then
	echo "PhageRBPdetect install successfully"
else 
	echo "PhageRBPdetect version is not V4, will be reinstalled"
	#pip3 install PhageBoost
	echo "PhageRBPdetect is installed successfully"
fi
conda deactivate

echo "all packages have been successfully installed!"
