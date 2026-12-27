package andrii.gontar.deye.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class QueueInfo {
    List<List<String>> today;
    List<List<String>> tomorrow;
}
