package andrii.gontar.deye;

import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.cli.*;
import tools.jackson.dataformat.toml.TomlMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
@Slf4j
public class Main {
    public static void main(String[] args) {
        Options options = new Options();
        Option configOption = new Option("c", "config", true, "config file in toml format");
        configOption.setRequired(true);
        options.addOption(configOption);
        HelpFormatter formatter = new HelpFormatter();
        Path fileLocation = null;
        try {
            CommandLineParser parser = new DefaultParser();
            CommandLine cmd = parser.parse(options, args);
            String filePath = cmd.getOptionValue(configOption);
            fileLocation = Paths.get(filePath);
            if (!Files.exists(fileLocation) || !Files.isRegularFile(fileLocation)) {
                throw new IOException("File "+fileLocation.toAbsolutePath()+" doesn't exists");
            }
        } catch (ParseException|IOException e) {
            log.warn("Pipeline was failed", e);
            formatter.printHelp("java -jar DreamLakeDeyeStat-1.0-SNAPSHOT-all.jar", options);
            System.exit(1);
        }

        TomlMapper mapper = new TomlMapper();
        FullConfig config = mapper.readValue(fileLocation, FullConfig.class);
        //TODO validate config
        DataHandlingService dataHandlingService = new DataHandlingService(config);
        dataHandlingService.processData();
    }

}