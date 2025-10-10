package com.zyy.base;

import com.zyy.utils.StringUtils;
import org.biojava.nbio.core.exceptions.CompoundNotFoundException;
import org.biojava.nbio.core.sequence.DataSource;
import org.biojava.nbio.core.sequence.TaxonomyID;
import org.biojava.nbio.core.sequence.features.DBReferenceInfo;
import org.biojava.nbio.core.sequence.io.FileProxyProteinSequenceCreator;
import org.biojava.nbio.core.sequence.io.GenbankReader;
import org.biojava.nbio.core.sequence.io.GenbankSequenceParser;
import org.biojava.nbio.core.sequence.io.template.SequenceCreatorInterface;
import org.biojava.nbio.core.sequence.io.template.SequenceHeaderParserInterface;
import org.biojava.nbio.core.sequence.template.AbstractSequence;
import org.biojava.nbio.core.sequence.template.Compound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 自定义的GenbankReader提取器，主要是biojava的GenbankReader在读取Accession时，
 * 当accession为空时，无法从LOCUS中得到有效的序列名称，当存在多个contig，并且每个
 * contig都没有accession时，会出问题，即最终只得到了一个contig，即最后一个，前面的都会被覆盖掉
 */
public class ZyyGenbankReader<S extends AbstractSequence<C>, C extends Compound> {

    private final SequenceCreatorInterface<C> sequenceCreator;
    private final GenbankSequenceParser<S, C> genbankParser;
    private final BufferedReader bufferedReader;
    private boolean closed;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public boolean isClosed() {
        return closed;
    }

    /**
     * If you are going to use {@link FileProxyProteinSequenceCreator} then do not use this constructor because we need details about
     * local file offsets for quick reads. {@link InputStream} does not give you the name of the stream to access quickly via file seek. A seek in
     * an {@link InputStream} is forced to read all the data so you don't gain anything.
     *
     * @param is {@link InputStream}
     * @param sequenceCreator {@link SequenceCreatorInterface}
     */
    public ZyyGenbankReader(final InputStream is, final SequenceCreatorInterface<C> sequenceCreator) {
        this.sequenceCreator = sequenceCreator;
        bufferedReader = new BufferedReader(new InputStreamReader(is));
        genbankParser = new GenbankSequenceParser<>();
        closed = false;
    }

    /**
     * The parsing is done in this method.<br>
     * This method will return all the available Genbank records
     * in the File or InputStream, closes the underlying resource,
     * and return the results in {@link LinkedHashMap}.<br>
     * You don't need to call {@link GenbankReader#close()} after calling this method.
     *
     * @return {@link HashMap} containing all the parsed Genbank records
     * present, starting current fileIndex onwards.
     * @throws OutOfMemoryError          if the input resource is larger than the allocated heap.
     * @see #process(int)
     */
    public LinkedHashMap<String, S> process() throws IOException, CompoundNotFoundException {
        LinkedHashMap<String, S> result = process(-1);
        close();
        return result;
    }

    /**
     * This method tries to parse maximum <code>max</code> records from
     * the open File or InputStream, and leaves the underlying resource open.<br>
     * <p>
     * Subsequent calls to the same method continue parsing the rest of the file.<br>
     * This is particularly useful when dealing with very big data files,
     * (e.g. NCBI nr database), which can't fit into memory and will take long
     * time before the first result is available.<br>
     * <b>N.B.</b>
     * <ul>
     * <li>This method can't be called after calling its NO-ARGUMENT twin.</li>
     * <li>remember to close the underlying resource when you are done.</li>
     * </ul>
     *
     * @param max maximum number of records to return.
     * @return {@link HashMap} containing maximum <code>max</code> parsed Genbank records
     * present, starting current fileIndex onwards.
     * @author Amr ALHOSSARY
     * @see #process()
     * @since 3.0.6
     */
    public LinkedHashMap<String, S> process(final int max) throws IOException, CompoundNotFoundException {

        if (closed) {
            throw new IOException("Cannot perform action: resource has been closed.");
        }

        LinkedHashMap<String, S> sequences = new LinkedHashMap<>();
        int i = 0;
        while (true) {
            if (max > 0 && i >= max) break;
            i++;
            String seqString = genbankParser.getSequence(bufferedReader, 0);
            //reached end of file?
            if (seqString == null) break;
            @SuppressWarnings("unchecked")
            S sequence = (S) sequenceCreator.getSequence(seqString, 0);
            if (StringUtils.isEmpty(genbankParser.getHeader())) {
                String header = "Contig" + i;
                genbankParser.getSequenceHeaderParser().setAccession(header);
                sequence.setOriginalHeader(header);
                genbankParser.getSequenceHeaderParser().parseHeader(header, sequence);
            } else {
                String[] strings = genbankParser.getHeader().split(" ");
                genbankParser.getSequenceHeaderParser().setAccession(strings[0]);
                genbankParser.getSequenceHeaderParser().parseHeader(genbankParser.getHeader(), sequence);
            }
            // add features to new sequence
            genbankParser.getFeatures().values().stream()
                    .flatMap(List::stream)
                    .forEach(sequence::addFeature);

            // add taxonomy ID to new sequence
            List<DBReferenceInfo> dbQualifier = genbankParser.getDatabaseReferences().get("db_xref");
            if (dbQualifier != null) {
                DBReferenceInfo q = dbQualifier.getFirst();
                sequence.setTaxonomy(new TaxonomyID(q.getDatabase() + ":" + q.getId(), DataSource.GENBANK));
            }

            sequences.put(sequence.getAccession().getID(), sequence);
        }

        return sequences;
    }

    public void close() {
        try {
            bufferedReader.close();
            this.closed = true;
        } catch (IOException e) {
            logger.error("Couldn't close the reader.", e);
            this.closed = false;
        }
    }
}


