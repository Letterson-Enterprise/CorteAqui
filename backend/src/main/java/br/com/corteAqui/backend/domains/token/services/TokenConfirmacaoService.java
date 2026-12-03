package br.com.corteAqui.backend.domains.token.services;

import br.com.corteAqui.backend.exceptions.ErroExcecao;
import br.com.corteAqui.backend.exceptions.RecursoNaoEncontradoExcecao;
import br.com.corteAqui.backend.domains.cliente.model.Cliente;
import br.com.corteAqui.backend.domains.token.model.Token;
import br.com.corteAqui.backend.domains.cliente.repository.ClienteRepository;
import br.com.corteAqui.backend.domains.token.repository.TokenRepository;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TokenConfirmacaoService {

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    /**
     * Método usado para gerar uma string aleatória de 6 dígitos.
     * É usado o método nextAlphanumeric da classe RandomStringUtils
     * da biblioteca Apache.commons.lang3.
     * Exemplo: fjipOW
     * @Autor: Jefferson Matheus
     * @return String
     */
    public String gerarTokenConfirmacao() {
        return RandomStringUtils.secure().nextAlphanumeric(6);
    }

    /**
     * Método utilizado para persistir o token de confirmação
     * gerado para o base de dados.
     * @Autor: Jefferson Matheus
     * @Params: usuarioId, id do usuário que será usado gravar na base de dados.
     * @Return: void
     */
    public void persistirTokenBanco(Long usuarioId) throws ErroExcecao {
        String tokenConfirmacao = gerarTokenConfirmacao();

        try {
            Cliente clienteBuscado = clienteRepository.encontrarClientePeloUsuario(usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoExcecao("Usuário não encontrado.", "ERROR: Recurso não encontrado."));
            Token token = new Token();
            token.setToken(tokenConfirmacao);
            token.setCliente(clienteBuscado);
            tokenRepository.save(token);
        } catch (Exception e) {
            throw new ErroExcecao("Erro interno do servidor ao persistir o token: " + e.getMessage(), "ERROR: Erro interno do servidor.");
        }
    }

    /**
     * Método utilizado para o barbeiro confirmar o token
     * e, consequentemente, o comparecimento do cliente.
     * @Autor: Letícia Geovana
     * @Params: usuarioId, id do usuário que será usado gravar na base de dados.
     * @Return: void
     **/
    public String confirmarTokenComBarbeiro() throws ErroExcecao {

    }
}
