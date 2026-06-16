package com.example.utils;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PayUtil {
    // @Resource
    // private AlipayConfig alipayConfig;

    // appid
    private final String APP_ID = "9021000162638605";
    // 应用私钥
    private final String APP_PRIVATE_KEY = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCjDMSBGFGvUwz6ah4mVUnA6U0hj4GJTNa8b1PC+OYep7RAcwsjnz95j0a/73M6+Msn85GSdpay5dkZFg6a46OZqMf3zkbeczTPWiwwriCgzAHx93+bdM8qOa+BbqoAbSto7vljBJP/NxNDec6MBmXyS5Xkt4Njc1GHtzXKwSO6HSUJAOo/SKA0afFFfLRnfw8vuTb3SmnBv5BvLF2F6zlfDINf1UKPdT0GJ51eongpvMXxXDWF6PgM/RpZjkRKzW7gqkru/DjbbZdC8TPembJz2Ftn//iwvaJrlet9WUrHA8STFUgJPOiUm5gtMTSFWnGoynYPEwgzZvdWe+T4OPTlAgMBAAECggEAe33/Exu9OoI3kS5weW4dd0v8jE+pt7kH5x6WnVRwzoUMY8f+htNlewdGeba9Wsv26uJyvjCtgP/PR03KcAu77HTGR+znBjLRq77LO2+W7NK3InHnJ3H4Oi4IvIp5nesRdt+Q6SsdgK5RG8kU5D8wVaxj8iAAFoHQHW9pAZD5I0sbrLaSbJmTOkFrg6ITe8rB6PMffzABtFED4s6PEk5VqlZpVNHNwtkeaeIKPNNPNYk43cQNChB27SWnJGcNJ8/WFRqQsikDPX9Np8VKIFnBTB37Kv3P32oKke6+qQ/UB8NoY2R0vvqY52bAGGcqPPuqzfn80sqjaOnqG/akYthTfQKBgQDYwR8BwEkiQDVedB7FKxAJaaUBfApqwqdDH0s3VK5Ekxpm/0aaIoVJ3oM5ZSekO1lKjIBePCDPZpDBYxefI9RIln4o/ezuVr0APh6gyDkpEXwYK5vti9/lY7TZUTfPskmAz87VDp57ACirILLyAeu+o4BTkp6EOYiqOVfTFQoM/wKBgQDAkl1u8yIhWlheCpyLlvygeQbNawmchMG1HebNaFvYJML9LwuMLMOMTMnzmYXSxtghh9+A9luNq8IZTIpJdXGbe40zrKHdEdC1rfDIQI94oNtbJVzoBUmfM0RigsibdNLv51946wlVBnoD0B5rwGYnjg+WpKpTxuKna9mUQThqGwKBgQDIJevfzhK6Edg2E7umDRGN34OCT2u/EWcpz+fAe+0/XSZwHSCwi1fQ0isSAJoOSM82y25tldAmM2tPZ5UUWh1Xub9dUrxJiMaVRsc5aCmABqk0GHCvdQ2V3+/LC/ghTVwaGcm/avRkV80118flOGjbbFa+1RCSwB22MaUrQK47OQKBgQC6HnxZWHobPEN+GMl2jKZ7vp1ZemNeuFyz3UOOMZfbDqS6qXaCs10IQ8tIOpBByFdqCPV2oiSYh3Hgm75oAy+bM82kLOyAStCqV4QJN4Sy9N0tea4SvdGLIbStdXPH9CBPKBN5PcjWOZ1CBCryv5C8GCxuz5WjxOyZHb678FFDEwKBgB81q/lOrhfKuYel/TqVORhmy1G9LEnh11zh/2qUmfISbHDUbeG4w8oEUzI16E0mhDnWg84Sy5FujQM3YIo/TmuUUt8fdG6gydHUiM6A0lVWGIbsorvlpsWOFIWqMiBO9bhLpeXRj8EKgd/ZMkaS6x+Sy3w4fwMuVche17T7ftyw";
    // 字符编码
    private final String CHARSET = "UTF-8";
    // 支付宝公钥
    private final String ALIPAY_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAhMcVIWApif+U1aGuWBRlrQrQC9VJBOR4tEdaJC9ERGepuZplgYCYPjtHUT+ohc3PmQJjKRFPLG1gXaly9kaX8ksu+sXqjsfQQexIzjje5cl1UTZlK4IABdA0/1lP6Amt+fzhAOoc09Sn+XrhwWKexmU/xqWu7gM3olksIRuRIktuyp0X2cYdTfQ/No6CN6yOk2ELg6qSFJuya1LFnzwL7L4HWC0zT/K1DJ2zCARP94ecStQpoe/rlenoev+CZl6Rfl7sT4t1GDH56grJrO0zAbsJdQ8uWdm90+SV8IR1T+LT/kWON6UEXr7jtZZ6MWe7HwEBco2rYXpCrT1astyTCQIDAQAB";
    // 网关地址
    private final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private final String FORMAT = "JSON";
    // 签名方式
    private final String SIGN_TYPE = "RSA2";
    // 支付宝异步通知路径,付款完毕后会异步调用本项目的方法,必须为公网地址
    private final String NOTIFY_URL = "http://127.0.0.1:9090/api/alipay/notify";
    // 支付宝同步通知路径,也就是当付款完毕后跳转本项目的页面,可以不是公网地址
    private final String RETURN_URL = "http://127.0.0.1:9090/api/alipay/return";
    private AlipayClient alipayClient = null;

    // 支付宝官方提供的接口
    public String sendRequestToAlipay(String outTradeNo, Float totalAmount, String subject) throws AlipayApiException {
        // 获得初始化的AlipayClient
        alipayClient = new DefaultAlipayClient(GATEWAY_URL, APP_ID, APP_PRIVATE_KEY, FORMAT, CHARSET, ALIPAY_PUBLIC_KEY,
                SIGN_TYPE);

        // 设置请求参数
        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
        alipayRequest.setReturnUrl(RETURN_URL);
        alipayRequest.setNotifyUrl(NOTIFY_URL);

        // 商品描述（可空）
        String body = "";
        alipayRequest.setBizContent("{\"out_trade_no\":\"" + outTradeNo + "\","
                + "\"total_amount\":\"" + totalAmount + "\","
                + "\"subject\":\"" + subject + "\","
                + "\"body\":\"" + body + "\","
                + "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");

        // 请求
        String result = alipayClient.pageExecute(alipayRequest).getBody();
        System.out.println("返回的结果是：" + result);
        return result;
    }

    // 通过订单编号查询
    public String query(String id) {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", id);
        request.setBizContent(bizContent.toString());
        AlipayTradeQueryResponse response = null;
        String body = null;
        try {
            response = alipayClient.execute(request);
            body = response.getBody();
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        if (response.isSuccess()) {
            System.out.println("调用成功");
        } else {
            System.out.println("调用失败");
        }
        return body;
    }

    public AlipayConfig getAlipayConfig() {
        AlipayConfig alipayConfig = new AlipayConfig();
        alipayConfig.setServerUrl(GATEWAY_URL);
        alipayConfig.setAppId(APP_ID);
        alipayConfig.setPrivateKey(APP_PRIVATE_KEY);
        alipayConfig.setFormat(FORMAT);
        alipayConfig.setAlipayPublicKey(ALIPAY_PUBLIC_KEY);
        alipayConfig.setCharset(CHARSET);
        alipayConfig.setSignType(SIGN_TYPE);
        return alipayConfig;
    }
}
