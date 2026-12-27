package andrii.gontar.deye;

import andrii.gontar.deye.config.FullConfig;
import andrii.gontar.deye.model.Day;
import andrii.gontar.deye.model.DeyeInfo;
import andrii.gontar.deye.model.Interval;
import andrii.gontar.deye.service.*;
import org.apache.commons.cli.*;
import tools.jackson.dataformat.toml.TomlMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {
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
            System.out.println(e.getMessage());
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