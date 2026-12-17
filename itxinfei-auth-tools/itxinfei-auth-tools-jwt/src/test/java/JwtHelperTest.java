import com.itxinfei.auth.auth.utils.JwtHelper;
import com.itxinfei.auth.auth.utils.JwtUserInfo;
import com.itxinfei.auth.auth.utils.Token;

/**
 * jwt 生成和解析 测试类
 *
 */
public class JwtHelperTest {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(JwtHelperTest.class);

    /**
     * 验证自己生成的 公钥私钥能否 成功生成token 解析token
     *
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {
        JwtUserInfo jwtInfo = new JwtUserInfo(1L, "itxinfei-auth", "心飞", 1L, 1L);
        int expire = 7200;

        //生成Token  注意： 确保该模块 itxinfei-auth-tools-jwt-starter/src/main/resources 目录下已经有了私钥
        Token token = JwtHelper.generateUserToken(jwtInfo, "pri.key", expire);
        log.info("{}", token);

        //解析Token  注意： 确保该模块 itxinfei-auth-tools-jwt-starter/src/main/resources 目录下已经有了公钥
        JwtUserInfo jwtFromToken = JwtHelper.getJwtFromToken(token.getToken(), "pub.key");
        log.info("{}", jwtFromToken);

    }

}
