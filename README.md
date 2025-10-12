# PHItools：A high-throughput, interactive, and scalable toolkit for the analysis of phage-host interaction
## 📌 Introduction
PHItools is a **‌standalone, cross-platform‌ bioinformatics toolkit** designed for **high-throughput analysis of phage-host interactions (PHI)**. It integrates ‌**‌100+ functions** and ‌**‌100GB+ phage-related databases**, providing an interactive GUI that eliminates the need for programming or command-line skills. Key applications include phage genome annotation, receptor-binding protein (RBP) prediction, host range analysis, and data visualization.

**GitHub Repository‌:** https://github.com/renshengxiangle/PHItools/

![Logo](https://github.com/renshengxiangle/PHItools/blob/main/logo.png "logo")
## 🛠️ Features
**1. Comprehensive Analysis Modules**
  + Phage‌: Genome assessment, taxonomy, lifestyle prediction, RBP/receptor identification.
  + Bacteria‌: Prophage detection, serotyping, MLST, virulence/resistance gene screening.
  + PHI Prediction‌: Host range prediction, phage-host interaction signal detection.
  + Sequence Tools‌: Assembly, annotation, alignment, and visualization (e.g., circular genome maps).
    
**2. User-Friendly Workflow‌**
  + Drag-and-drop modules to build custom pipelines (e.g., batch RBP prediction).
  + Pre-loaded templates for common tasks (e.g., <kbd>PhageReport</kbd>/<kbd>BacReport</kbd> for comprehensive genome analysis).
    
**3. ‌Integrated Databases & Tools‌**
  + Curated databases from [PhageScope](https://phagescope.deepomics.org/), [PhageRBPdetection](https://github.com/dimiboeckaerts/PhageRBPdetection), and [PhReD](https://portal.bio-conversion.org/home/phred).
  + Built-in tools like [Bandage](https://github.com/rrwick/Bandage) (assembly visualization), [FastQC](https://www.bioinformatics.babraham.ac.uk/projects/fastqc/) (quality control), and [Mauve](https://darlinglab.org/mauve/mauve.html) (genome alignment).
    
**4. Scalability**
  + Custom module designer for adding new tools.
  + Supports Linux/Windows (Java-based; some modules require Linux).

## 📥 Installation
**1. Dependency Setup**
  + **conda:** Required for core functionality. Recommend installing [Miniconda](https://www.anaconda.com/docs/main)
  + **Java23+:** Required for core functionality. This dependency is included in the package and does not require additional download and installation
    
**2. Download & Unzip**
  + Download the latest release from [GitHub Releases](https://github.com/renshengxiangle/PHItools/releases/tag/v1.0).
  + Unzip the package:
      - Use decompression software to extract the package to the specified path
      - Alternatively, in a Linux terminal, enter:  
    `unzip PHItools_vX.X.zip -d /your/install/path/`

**3. Database Installation**  
There are two ways to install dependent databases：
  + **Download:** [PHI_DB](https://zenodo.org/records/17302607/files/PHI_DB.tar.gz?download=1), [binaries](https://zenodo.org/records/17302865/files/binaries.tar.gz?download=1), and [tools](https://zenodo.org/records/17302865/files/tools.tar.gz?download=1)
  + extract the databases (100GB+) to the software directory:
  <pre>
    cd /path/to/PHItools
    wget https://zenodo.org/records/17302607/files/PHI_DB.tar.gz
    wget https://zenodo.org/records/17302865/files/binaries.tar.gz
    wget https://zenodo.org/records/17302865/files/tools.tar.gz
    tar -xvf PHI_DB.tar.gz -C ./PHI_DB
    tar -xvf binaries.tar.gz -C ./modules/binaries
    tar -xvf tools.tar.gz -C ./modules/tools
    rm -rf PHI_DB.tar.gz
    rm -rf binaries.tar.gz
    rm -rf tools.tar.gz
    bash ./modules/loadingPackages.sh
  </pre>
  + It can also be automatically downloaded and installed through the user interface: menu "Help" ->"Loading module packages"

## 🚀 Quick Start
**1. Launch PHItools**  
<pre>
  cd /path/to/PHItools/
  ./launch.sh
</pre>
**2. Example Workflow**
  + Drag <kbd>BatchInputs</kdb> , <kbd>PhageRBPdetect</kbd> , and <kbd>Outputs</kbd> to the workbench.
  + Connect modules, set parameters, and click ‌Start‌.
## 📞 Contact
For issues or feature requests, contact:
  + Developer‌: Yuanyang Zhao
  + Organization‌: Qingdao NABT Phagepharm Bio-tech Co., Ltd.
  + Email‌: 1242994683@qq.com
## 📜 License
Non-commercial use only. For commercial licensing, contact the developers.

PHItools accelerates phage research by bridging bioinformatics and wet-lab biology!

![example](https://github.com/renshengxiangle/PHItools/blob/main/example.png "User interface")


























